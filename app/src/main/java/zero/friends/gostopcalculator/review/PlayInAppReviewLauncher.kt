package zero.friends.gostopcalculator.review

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import zero.friends.gostopcalculator.NetWorkChecker
import zero.friends.gostopcalculator.ui.MainActivity
import zero.friends.gostopcalculator.util.log
import zero.friends.gostopcalculator.util.review.InAppReviewLauncher
import zero.friends.gostopcalculator.util.review.InAppReviewRequestToken
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean

internal fun isActivityEligibleForReview(
    isAdShowing: Boolean,
    isFinishing: Boolean,
    isDestroyed: Boolean,
    isAtLeastResumed: Boolean,
    hasWindowFocus: Boolean,
): Boolean = !isAdShowing && !isFinishing && !isDestroyed && isAtLeastResumed && hasWindowFocus

class PlayInAppReviewLauncher private constructor(
    private val applicationContext: Context?,
    private val customReviewManagerProvider: (() -> ReviewManager?)?,
    private val customActivityProvider: (() -> ComponentActivity?)?,
    private val isOnlineProvider: () -> Boolean,
    private val isAdShowing: () -> Boolean,
    private val windowFocusChecker: (ComponentActivity) -> Boolean,
    private val debugLogger: (String) -> Unit,
    private val errorLogger: (String) -> Unit,
) : InAppReviewLauncher {

    constructor(
        application: Application,
        netWorkChecker: NetWorkChecker,
        isAdShowing: () -> Boolean,
    ) : this(
        applicationContext = application.applicationContext,
        customReviewManagerProvider = null,
        customActivityProvider = null,
        isOnlineProvider = { netWorkChecker.isCurrentlyConnected() },
        isAdShowing = isAdShowing,
        windowFocusChecker = { activity -> activity.hasWindowFocus() },
        debugLogger = { message -> log.d(message) },
        errorLogger = { message -> log.e(message) },
    ) {
        application.registerActivityLifecycleCallbacks(lifecycleCallbacks)
    }

    @Volatile
    private var resumedActivityRef: WeakReference<ComponentActivity>? = null

    @Volatile
    private var cachedReviewManager: ReviewManager? = null

    private val lifecycleCallbacks = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
        override fun onActivityStarted(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        override fun onActivityStopped(activity: Activity) = Unit

        override fun onActivityResumed(activity: Activity) {
            if (activity is MainActivity) {
                resumedActivityRef = WeakReference(activity)
            }
        }

        override fun onActivityPaused(activity: Activity) {
            if (resumedActivityRef?.get() === activity) {
                resumedActivityRef = null
            }
        }

        override fun onActivityDestroyed(activity: Activity) {
            if (resumedActivityRef?.get() === activity) {
                resumedActivityRef = null
            }
        }
    }

    override fun isOnline(): Boolean = isOnlineProvider()

    override fun canRequestReviewNow(): Boolean = eligibleActivityIfReady() != null

    override fun launchReview(
        token: InAppReviewRequestToken,
        onComplete: (Boolean) -> Unit,
    ) {
        val completed = AtomicBoolean(false)
        fun finish(launched: Boolean) {
            if (completed.compareAndSet(false, true)) {
                onComplete(launched)
            }
        }

        if (token.isCancelled() || !isOnline() || eligibleActivityIfReady() == null) {
            finish(false)
            return
        }

        val reviewManager = resolveReviewManager()
        if (reviewManager == null) {
            finish(false)
            return
        }

        runCatching {
            reviewManager.requestReviewFlow().addOnCompleteListener { requestTask ->
                if (token.isCancelled()) {
                    finish(false)
                    return@addOnCompleteListener
                }
                if (!requestTask.isSuccessful) {
                    errorLogger("[InAppReview] requestReviewFlow failed: ${requestTask.exception?.message}")
                    finish(false)
                    return@addOnCompleteListener
                }
                val reviewInfo = requestTask.result
                val activity = eligibleActivityIfReady()
                if (reviewInfo == null || activity == null || !isOnline()) {
                    finish(false)
                    return@addOnCompleteListener
                }
                runCatching {
                    reviewManager.launchReviewFlow(activity, reviewInfo)
                        .addOnFailureListener { error ->
                            errorLogger("[InAppReview] launchReviewFlow failed: ${error.message}")
                        }
                    // launchReviewFlow Task는 사용자가 리뷰를 닫을 때 끝나므로 정상 호출 시점에 즉시 요청 완료로 기록한다.
                    finish(true)
                }.onFailure { error ->
                    errorLogger("[InAppReview] launchReviewFlow threw: ${error.message}")
                    finish(false)
                }
            }
        }.onFailure { error ->
            errorLogger("[InAppReview] requestReviewFlow threw: ${error.message}")
            finish(false)
        }
    }

    override fun logDebug(message: String) {
        debugLogger(message)
    }

    private fun eligibleActivityIfReady(): ComponentActivity? {
        if (isAdShowing()) return null
        val activity = customActivityProvider?.invoke() ?: resumedActivityRef?.get() ?: return null
        val eligible = isActivityEligibleForReview(
            isAdShowing = false,
            isFinishing = activity.isFinishing,
            isDestroyed = activity.isDestroyed,
            isAtLeastResumed = activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
            hasWindowFocus = windowFocusChecker(activity),
        )
        return if (eligible) activity else null
    }

    private fun resolveReviewManager(): ReviewManager? {
        cachedReviewManager?.let { return it }
        return synchronized(this) {
            cachedReviewManager ?: runCatching {
                customReviewManagerProvider?.invoke()
                    ?: applicationContext?.let { ReviewManagerFactory.create(it) }
            }.onFailure { error ->
                errorLogger("[InAppReview] ReviewManagerFactory.create failed: ${error.message}")
            }.getOrNull()?.also { manager ->
                cachedReviewManager = manager
            }
        }
    }

    internal companion object {
        fun createForTesting(
            reviewManagerProvider: () -> ReviewManager?,
            isOnlineProvider: () -> Boolean,
            isAdShowing: () -> Boolean,
            activityProvider: () -> ComponentActivity?,
            windowFocusChecker: (ComponentActivity) -> Boolean = { true },
            debugLogger: (String) -> Unit = {},
            errorLogger: (String) -> Unit = {},
        ): PlayInAppReviewLauncher = PlayInAppReviewLauncher(
            applicationContext = null,
            customReviewManagerProvider = reviewManagerProvider,
            customActivityProvider = activityProvider,
            isOnlineProvider = isOnlineProvider,
            isAdShowing = isAdShowing,
            windowFocusChecker = windowFocusChecker,
            debugLogger = debugLogger,
            errorLogger = errorLogger,
        )
    }
}
