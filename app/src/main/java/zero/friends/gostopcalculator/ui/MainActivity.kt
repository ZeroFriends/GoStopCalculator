package zero.friends.gostopcalculator.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import zero.friends.gostopcalculator.BuildConfig
import zero.friends.gostopcalculator.GoogleAdmob
import zero.friends.gostopcalculator.GoStopApplication
import zero.friends.gostopcalculator.ads.MobileAdsSdkInitializer
import zero.friends.gostopcalculator.navigation.AppNavigator
import zero.friends.gostopcalculator.update.AndroidForceUpdateGateway
import zero.friends.gostopcalculator.util.log
import zero.friends.gostopcalculator.util.update.ForceUpdateGatewayRegistry

class MainActivity : ComponentActivity() {
    private var resumeReviewJob: Job? = null
    private var forceUpdateJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.argb(0x80, 0x1b, 0x1b, 0x1b),
            ),
        )

        syncTestLaunchFlags(intent)

        val app = application as? GoStopApplication
        if (savedInstanceState != null) {
            app?.appComponent?.inAppReviewCoordinator?.clearPendingShareReview()
        }
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                val appComponent = app?.appComponent ?: return
                forceUpdateJob?.cancel()
                forceUpdateJob = lifecycleScope.launch {
                    appComponent.forceUpdateCoordinator.checkForUpdate()
                }
            }

            override fun onResume(owner: LifecycleOwner) {
                val appComponent = app?.appComponent ?: return
                resumeReviewJob?.cancel()
                resumeReviewJob = lifecycleScope.launch {
                    appComponent.inAppReviewCoordinator.onAppResumedAfterShare {
                        appComponent.forceUpdateCoordinator.uiState.value.isUpdateRequired
                    }
                }
            }

            override fun onPause(owner: LifecycleOwner) {
                resumeReviewJob?.cancel()
                resumeReviewJob = null
            }

            override fun onStop(owner: LifecycleOwner) {
                forceUpdateJob?.cancel()
                forceUpdateJob = null
            }
        })
        MobileAdsSdkInitializer.ensureInitialized(applicationContext) {
            app?.androidAppComponent?.googleAdmob?.reload()
        }

        setContent {
            Box(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                val appComponent = app?.appComponent
                val showAd: ((() -> Unit) -> Unit) = { onCompleted ->
                    val admob = app?.androidAppComponent?.googleAdmob
                    if (admob != null) {
                        admob.showAd(this@MainActivity) {
                            onCompleted()
                        }
                    } else {
                        log.e("googleAdmob instance is null in MainActivity!")
                        onCompleted()
                    }
                }
                val shouldGateOfflineAd: () -> Boolean = {
                    app?.androidAppComponent?.googleAdmob?.shouldGateOfflineAd() == true
                }
                val onRetryNetwork: () -> Boolean = {
                    val admob = app?.androidAppComponent?.googleAdmob
                    val connected = admob?.isNetworkConnected() ?: true
                    if (connected) {
                        admob?.reload()
                    }
                    connected
                }
                val onContinueOffline: () -> Unit = {
                    app?.androidAppComponent?.googleAdmob?.markOfflineGateContinued()
                }
                if (appComponent != null) {
                    AppNavigator(
                        appComponent = appComponent,
                        showDebugAdToggle = BuildConfig.DEBUG,
                        onCloseApp = { finish() },
                        onShowAd = showAd,
                        shouldGateOfflineAd = shouldGateOfflineAd,
                        onRetryNetwork = onRetryNetwork,
                        onContinueOffline = onContinueOffline,
                    )
                } else {
                    AppNavigator(
                        showDebugAdToggle = BuildConfig.DEBUG,
                        onCloseApp = { finish() },
                        onShowAd = showAd,
                        shouldGateOfflineAd = shouldGateOfflineAd,
                        onRetryNetwork = onRetryNetwork,
                        onContinueOffline = onContinueOffline,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        syncTestLaunchFlags(intent)
    }

    private fun syncTestLaunchFlags(intent: Intent?) {
        if (!BuildConfig.DEBUG || intent == null) return
        if (intent.hasBooleanFlag("DISABLE_FORCE_UPDATE")) {
            (ForceUpdateGatewayRegistry.current() as? AndroidForceUpdateGateway)?.setDisabledForTesting(true)
        }
        if (intent.hasBooleanFlag("DISABLE_ADS")) {
            GoogleAdmob.isDebugAdEnabled = false
        } else if (intent.hasBooleanFlag("ENABLE_DEBUG_ADS")) {
            GoogleAdmob.isDebugAdEnabled = true
        }
    }

    private fun Intent.hasBooleanFlag(key: String): Boolean =
        getBooleanExtra(key, false) || getStringExtra(key).equals("true", ignoreCase = true)
}
