package zero.friends.gostopcalculator.update

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import zero.friends.gostopcalculator.BuildConfig
import zero.friends.gostopcalculator.R
import zero.friends.gostopcalculator.util.log
import zero.friends.gostopcalculator.util.update.ForceUpdateConfig
import zero.friends.gostopcalculator.util.update.ForceUpdateGateway
import java.net.URI
import java.util.concurrent.atomic.AtomicBoolean

internal fun parseMinVersionCode(raw: String?): Long =
    raw?.trim()?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L

internal fun isAllowedPlayStoreUrl(storeUrl: String): Boolean {
    val uri = runCatching { URI(storeUrl.trim()) }.getOrNull() ?: return false
    val scheme = uri.scheme?.lowercase() ?: return false
    val host = uri.host?.lowercase() ?: return false
    return (scheme == "market" && host == "details") ||
        (scheme == "https" && host == "play.google.com")
}

class AndroidForceUpdateGateway(
    context: Context,
) : ForceUpdateGateway {

    private val appContext = context.applicationContext
    private val marketUrl = "market://details?id=${appContext.packageName}"
    private val webStoreUrl = "https://play.google.com/store/apps/details?id=${appContext.packageName}"

    @Volatile
    private var cachedInitTask: Task<FirebaseRemoteConfig>? = null

    @Volatile
    private var cachedRemoteConfig: FirebaseRemoteConfig? = null

    @Volatile
    private var disabledForTesting: Boolean = false

    fun setDisabledForTesting(disabled: Boolean) {
        if (BuildConfig.DEBUG) {
            disabledForTesting = disabled
        }
    }

    override fun currentBuildNumber(): Long = BuildConfig.VERSION_CODE.toLong()

    override fun isDisabledForTesting(): Boolean = BuildConfig.DEBUG && disabledForTesting

    override fun getActivatedConfig(): ForceUpdateConfig {
        val minBuild = runCatching {
            val remoteConfig = cachedRemoteConfig ?: Firebase.remoteConfig
            parseMinVersionCode(remoteConfig.getString(KEY_ANDROID_MIN_VERSION_CODE))
        }.getOrDefault(0L)
        return ForceUpdateConfig(
            minRequiredBuild = minBuild,
            storeUrl = marketUrl,
        )
    }

    override fun fetchConfig(
        forceRefresh: Boolean,
        onComplete: (ForceUpdateConfig?) -> Unit,
    ) {
        val finished = AtomicBoolean(false)
        fun complete(config: ForceUpdateConfig?) {
            if (finished.compareAndSet(false, true)) {
                onComplete(config)
            }
        }

        val initTask = resolveRemoteConfigTask()
        if (initTask == null) {
            complete(null)
            return
        }

        runCatching {
            val fetchTask = initTask.continueWithTask { task ->
                val remoteConfig = task.result
                if (forceRefresh && !BuildConfig.DEBUG) {
                    remoteConfig.fetch(BLOCKED_REFRESH_INTERVAL_SECONDS).continueWithTask { fetchResult ->
                        if (fetchResult.isSuccessful) {
                            remoteConfig.activate()
                        } else {
                            Tasks.forException(
                                fetchResult.exception ?: IllegalStateException("RemoteConfig fetch failed")
                            )
                        }
                    }
                } else {
                    remoteConfig.fetchAndActivate()
                }
            }
            fetchTask.addOnCompleteListener { task ->
                runCatching {
                    if (task.isSuccessful) {
                        complete(getActivatedConfig())
                    } else {
                        logDebug("[ForceUpdate] fetchAndActivate failed: ${task.exception?.message}")
                        complete(null)
                    }
                }.onFailure { error ->
                    logDebug("[ForceUpdate] fetch completion handler failed: ${error.message}")
                    complete(null)
                }
            }
        }.onFailure { error ->
            logDebug("[ForceUpdate] fetchAndActivate threw: ${error.message}")
            complete(null)
        }
    }

    override fun openStore(storeUrl: String): Boolean {
        val primaryUrl = storeUrl.trim().takeIf { isAllowedPlayStoreUrl(it) } ?: webStoreUrl
        val primaryIntent = Intent(Intent.ACTION_VIEW, primaryUrl.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedPrimary = runCatching {
            appContext.startActivity(primaryIntent)
            true
        }.getOrDefault(false)
        if (openedPrimary) return true

        val fallbackIntent = Intent(Intent.ACTION_VIEW, webStoreUrl.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            appContext.startActivity(fallbackIntent)
            true
        }.onFailure { error ->
            log.e("[ForceUpdate] failed to open Play Store: ${error.message}")
        }.getOrDefault(false)
    }

    override fun logDebug(message: String) {
        log.d(message)
    }

    private fun resolveRemoteConfigTask(): Task<FirebaseRemoteConfig>? {
        cachedInitTask?.let { return it }
        return synchronized(this) {
            cachedInitTask ?: runCatching {
                val remoteConfig = Firebase.remoteConfig
                cachedRemoteConfig = remoteConfig
                val configSettings = remoteConfigSettings {
                    minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0L else RELEASE_FETCH_INTERVAL_SECONDS
                    fetchTimeoutInSeconds = FETCH_TIMEOUT_SECONDS
                }
                Tasks.whenAll(
                    remoteConfig.setConfigSettingsAsync(configSettings),
                    remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults),
                ).continueWith { setupTask ->
                    if (!setupTask.isSuccessful) {
                        log.e("[ForceUpdate] Firebase RemoteConfig setup failed: ${setupTask.exception?.message}")
                    }
                    remoteConfig
                }
            }.onFailure { error ->
                log.e("[ForceUpdate] Firebase RemoteConfig init failed: ${error.message}")
            }.getOrNull()?.also { task ->
                cachedInitTask = task
            }
        }
    }

    private companion object {
        const val KEY_ANDROID_MIN_VERSION_CODE = "android_min_version_code"
        const val RELEASE_FETCH_INTERVAL_SECONDS = 3600L
        const val BLOCKED_REFRESH_INTERVAL_SECONDS = 60L
        const val FETCH_TIMEOUT_SECONDS = 5L
    }
}
