package zero.friends.gostopcalculator.util.review

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withTimeoutOrNull
import zero.friends.domain.preference.AppPreference
import kotlin.concurrent.Volatile
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class InAppReviewCoordinator(
    private val appPreference: AppPreference,
    private val launcher: InAppReviewLauncher,
    private val clock: Clock = Clock.System,
    private val minCompletedRounds: Int = DEFAULT_MIN_COMPLETED_ROUNDS,
    private val cooldown: Duration = DEFAULT_COOLDOWN,
    private val shareReturnWindow: Duration = DEFAULT_SHARE_RETURN_WINDOW,
    private val settleDelay: Duration = DEFAULT_SETTLE_DELAY,
    private val launchTimeout: Duration = DEFAULT_LAUNCH_TIMEOUT,
) {
    private enum class ReviewTrigger(
        val logName: String,
        val requireMinRounds: Boolean,
    ) {
        POST_RESULT_BOARD("post_result_board", requireMinRounds = true),
        SHARE_COMPLETED("share_completed", requireMinRounds = false),
        SHARE_RESUMED("share_resumed", requireMinRounds = false),
    }

    private class CancellableRequestToken : InAppReviewRequestToken {
        @Volatile
        var cancelled: Boolean = false

        @Volatile
        var cooldownRecorded: Boolean = false

        override fun isCancelled(): Boolean = cancelled
    }

    private val requestMutex = Mutex()

    @Volatile
    private var hasPendingPostResultReview: Boolean = false

    @Volatile
    private var isResultScreenActive: Boolean = false

    @Volatile
    private var pendingShareLaunchedAt: Instant? = null

    fun onRoundCompleted() {
        runCatching {
            val total = appPreference.incrementCompletedRoundCount()
            launcher.logDebug("[InAppReview] round completed. total=$total")
        }.onFailure { error ->
            launcher.logDebug("[InAppReview] failed to increment round count: ${error.message}")
        }
    }

    fun onResultScreenEntered() {
        hasPendingPostResultReview = true
        isResultScreenActive = true
    }

    fun onResultScreenExited() {
        isResultScreenActive = false
    }

    fun markResultScreenViewed() {
        hasPendingPostResultReview = true
    }

    fun clearPendingPostResultReview() {
        hasPendingPostResultReview = false
    }

    fun clearPendingShareReview() {
        pendingShareLaunchedAt = null
    }

    fun clearPendingReviewTriggers() {
        hasPendingPostResultReview = false
        pendingShareLaunchedAt = null
    }

    fun onShareSheetLaunchedAsync() {
        pendingShareLaunchedAt = clock.now()
    }

    suspend fun onBoardScreenVisible(hasBlockingOverlay: () -> Boolean = { false }): Boolean {
        if (!hasPendingPostResultReview) return false
        hasPendingPostResultReview = false
        return requestReviewIfEligible(
            trigger = ReviewTrigger.POST_RESULT_BOARD,
            isContextStillValid = { !hasBlockingOverlay() },
        )
    }

    suspend fun onShareCompleted(hasBlockingOverlay: () -> Boolean = { false }): Boolean {
        pendingShareLaunchedAt = null
        return requestReviewIfEligible(
            trigger = ReviewTrigger.SHARE_COMPLETED,
            isContextStillValid = { !hasBlockingOverlay() },
        )
    }

    suspend fun onAppResumedAfterShare(hasBlockingOverlay: () -> Boolean = { false }): Boolean {
        val launchedAt = pendingShareLaunchedAt ?: return false
        pendingShareLaunchedAt = null
        if (!isResultScreenActive) return false
        val elapsed = clock.now() - launchedAt
        if (elapsed < Duration.ZERO || elapsed > shareReturnWindow) {
            launcher.logDebug("[InAppReview] skipped share resume review; elapsed=$elapsed")
            return false
        }
        return requestReviewIfEligible(
            trigger = ReviewTrigger.SHARE_RESUMED,
            isContextStillValid = { isResultScreenActive && !hasBlockingOverlay() },
        )
    }

    private suspend fun requestReviewIfEligible(
        trigger: ReviewTrigger,
        isContextStillValid: () -> Boolean,
    ): Boolean {
        if (!requestMutex.tryLock()) return false
        return try {
            if (trigger.requireMinRounds && appPreference.getCompletedRoundCount() < minCompletedRounds) {
                return false
            }
            if (isInCooldown(clock.now())) {
                return false
            }
            if (!launcher.isOnline()) {
                return false
            }

            if (settleDelay > Duration.ZERO) {
                delay(settleDelay)
            }

            if (
                !isContextStillValid() ||
                isInCooldown(clock.now()) ||
                !launcher.isOnline() ||
                !launcher.canRequestReviewNow()
            ) {
                return false
            }

            launchWithCancellationAndTimeout(trigger)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            launcher.logDebug("[InAppReview] failed during ${trigger.logName}: ${e.message}")
            false
        } finally {
            requestMutex.unlock()
        }
    }

    private fun isInCooldown(now: Instant): Boolean {
        val lastMillis = appPreference.getLastReviewRequestedAtMillis()
        if (lastMillis <= 0L) return false
        val elapsed = now - Instant.fromEpochMilliseconds(lastMillis)
        return elapsed >= Duration.ZERO && elapsed < cooldown
    }

    private suspend fun launchWithCancellationAndTimeout(trigger: ReviewTrigger): Boolean {
        val token = CancellableRequestToken()
        val result = CompletableDeferred<Boolean>()
        try {
            launcher.launchReview(token) { launched ->
                if (launched && !token.cooldownRecorded) {
                    token.cooldownRecorded = true
                    runCatching {
                        appPreference.setLastReviewRequestedAtMillis(clock.now().toEpochMilliseconds())
                    }
                    launcher.logDebug("[InAppReview] review flow requested (${trigger.logName})")
                } else if (!launched) {
                    launcher.logDebug("[InAppReview] review flow did not launch (${trigger.logName})")
                }
                result.complete(launched)
            }
        } catch (e: CancellationException) {
            token.cancelled = true
            result.complete(false)
            throw e
        } catch (e: Exception) {
            launcher.logDebug("[InAppReview] launchReview threw (${trigger.logName}): ${e.message}")
            result.complete(false)
        }

        return try {
            val completed = withTimeoutOrNull(launchTimeout) {
                result.await()
            }
            if (completed == null) {
                token.cancelled = true
                launcher.logDebug("[InAppReview] review flow timed out (${trigger.logName})")
                false
            } else {
                completed
            }
        } catch (e: CancellationException) {
            token.cancelled = true
            throw e
        }
    }

    companion object {
        const val DEFAULT_MIN_COMPLETED_ROUNDS: Int = 3
        val DEFAULT_COOLDOWN: Duration = 60.days
        val DEFAULT_SHARE_RETURN_WINDOW: Duration = 3.minutes
        val DEFAULT_SETTLE_DELAY: Duration = 600.milliseconds
        val DEFAULT_LAUNCH_TIMEOUT: Duration = 10.seconds
    }
}
