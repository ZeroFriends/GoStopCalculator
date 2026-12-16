package zero.friends.gostopcalculator.util.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import zero.friends.domain.preference.AppPreference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class ForceUpdateUiState(
    val isUpdateRequired: Boolean = false,
    val storeUrl: String = "",
)

class ForceUpdateCoordinator(
    private val appPreference: AppPreference,
    private val gateway: ForceUpdateGateway,
    private val fetchTimeout: Duration = DEFAULT_FETCH_TIMEOUT,
) {
    private class CheckCancelledByOwnerException : Exception()

    private val stateMutex = Mutex()
    private var inFlightCheck: CompletableDeferred<Boolean>? = null
    private val _uiState = MutableStateFlow(ForceUpdateUiState())
    val uiState: StateFlow<ForceUpdateUiState> = _uiState.asStateFlow()

    suspend fun checkForUpdate(): Boolean {
        while (true) {
            var existing: CompletableDeferred<Boolean>? = null
            var owned: CompletableDeferred<Boolean>? = null
            stateMutex.withLock {
                val current = inFlightCheck
                if (current != null && !current.isCompleted) {
                    existing = current
                } else {
                    val created = CompletableDeferred<Boolean>()
                    inFlightCheck = created
                    owned = created
                }
            }

            if (existing != null) {
                return try {
                    existing.await()
                } catch (_: CheckCancelledByOwnerException) {
                    continue
                }
            }

            val deferred = requireNotNull(owned)
            return try {
                val result = performCheck()
                deferred.complete(result)
                result
            } catch (e: CancellationException) {
                // 다른 호출자가 대기 중일 때 취소되면 실패로 종료하지 않고 다음 호출자가 이어서 실행하도록 넘긴다.
                deferred.completeExceptionally(CheckCancelledByOwnerException())
                throw e
            } catch (e: Exception) {
                gateway.logDebug("[ForceUpdate] check failed: ${e.message}")
                val fallbackRequired = _uiState.value.isUpdateRequired
                deferred.complete(fallbackRequired)
                fallbackRequired
            } finally {
                withContext(NonCancellable) {
                    stateMutex.withLock {
                        if (inFlightCheck === deferred) {
                            inFlightCheck = null
                        }
                    }
                }
            }
        }
    }

    private suspend fun performCheck(): Boolean {
        if (gateway.isDisabledForTesting()) {
            _uiState.value = ForceUpdateUiState()
            return false
        }

        val currentBuild = gateway.currentBuildNumber()
        if (currentBuild <= 0L) {
            _uiState.value = ForceUpdateUiState()
            gateway.logDebug("[ForceUpdate] skip check due to invalid currentBuild=$currentBuild")
            return false
        }

        val cachedMinBuild = runCatching { appPreference.getCachedMinRequiredBuild() }
            .getOrDefault(0L)
            .coerceAtLeast(0L)
        val cachedStoreUrl = runCatching { appPreference.getCachedForceUpdateStoreUrl() }
            .getOrDefault("")
            .trim()
        val preActivated = runCatching { gateway.getActivatedConfig() }.getOrNull()
        val preBlockStoreUrl = resolveStoreUrl(
            preActivated?.storeUrl,
            cachedStoreUrl,
            _uiState.value.storeUrl,
        )
        if (cachedMinBuild > 0L && cachedMinBuild > currentBuild && preBlockStoreUrl.isNotBlank()) {
            applyUpdatePolicy(
                minRequiredBuild = cachedMinBuild,
                storeUrl = preBlockStoreUrl,
                currentBuild = currentBuild,
            )
        }

        val isCurrentlyBlocked = _uiState.value.isUpdateRequired ||
            (cachedMinBuild > 0L && cachedMinBuild > currentBuild)
        val fetched = fetchConfigWithTimeout(forceRefresh = isCurrentlyBlocked)
        if (fetched != null) {
            return applyFetchedConfig(
                fetched = fetched,
                currentBuild = currentBuild,
            )
        }

        val activated = runCatching { gateway.getActivatedConfig() }.getOrNull()
        val activatedMinBuild = activated?.minRequiredBuild?.coerceAtLeast(0L) ?: 0L
        val effectiveMinBuild = maxOf(cachedMinBuild, activatedMinBuild)
        val effectiveStoreUrl = resolveStoreUrl(
            activated?.storeUrl,
            cachedStoreUrl,
            _uiState.value.storeUrl,
        )
        val required = applyUpdatePolicy(
            minRequiredBuild = effectiveMinBuild,
            storeUrl = effectiveStoreUrl,
            currentBuild = currentBuild,
        )
        gateway.logDebug(
            "[ForceUpdate] fallback cachedMinBuild=$cachedMinBuild, activatedMinBuild=$activatedMinBuild, current=$currentBuild, required=$required"
        )
        return required
    }

    private fun applyFetchedConfig(
        fetched: ForceUpdateConfig,
        currentBuild: Long,
    ): Boolean {
        val sanitizedMinBuild = fetched.minRequiredBuild.coerceAtLeast(0L)
        val sanitizedStoreUrl = fetched.storeUrl.trim()
        runCatching { appPreference.setCachedMinRequiredBuild(sanitizedMinBuild) }
        runCatching { appPreference.setCachedForceUpdateStoreUrl(sanitizedStoreUrl) }
        val required = applyUpdatePolicy(
            minRequiredBuild = sanitizedMinBuild,
            storeUrl = sanitizedStoreUrl,
            currentBuild = currentBuild,
        )
        gateway.logDebug(
            "[ForceUpdate] fetched minBuild=$sanitizedMinBuild, current=$currentBuild, required=$required"
        )
        return required
    }

    private fun applyUpdatePolicy(
        minRequiredBuild: Long,
        storeUrl: String,
        currentBuild: Long,
    ): Boolean {
        val sanitizedMinBuild = minRequiredBuild.coerceAtLeast(0L)
        val sanitizedStoreUrl = storeUrl.trim()
        val required = currentBuild > 0L &&
            sanitizedMinBuild > 0L &&
            sanitizedMinBuild > currentBuild &&
            sanitizedStoreUrl.isNotBlank()
        _uiState.value = ForceUpdateUiState(
            isUpdateRequired = required,
            storeUrl = if (required) sanitizedStoreUrl else "",
        )
        return required
    }

    private fun resolveStoreUrl(vararg candidates: String?): String =
        candidates
            .firstOrNull { !it.isNullOrBlank() }
            ?.trim()
            .orEmpty()

    fun onUpdateClick() {
        val url = _uiState.value.storeUrl
        if (url.isBlank()) return
        runCatching {
            gateway.openStore(url)
        }.onFailure { error ->
            gateway.logDebug("[ForceUpdate] openStore failed: ${error.message}")
        }
    }

    private suspend fun fetchConfigWithTimeout(forceRefresh: Boolean): ForceUpdateConfig? {
        val result = CompletableDeferred<ForceUpdateConfig?>()
        try {
            gateway.fetchConfig(forceRefresh = forceRefresh) { config ->
                val completedOnTime = result.complete(config)
                if (!completedOnTime && config != null && !gateway.isDisabledForTesting()) {
                    val latestBuild = gateway.currentBuildNumber()
                    if (latestBuild > 0L) {
                        applyFetchedConfig(config, latestBuild)
                    }
                }
            }
        } catch (e: CancellationException) {
            result.complete(null)
            throw e
        } catch (e: Exception) {
            gateway.logDebug("[ForceUpdate] fetchConfig threw: ${e.message}")
            result.complete(null)
        }
        val fetched = withTimeoutOrNull(fetchTimeout) {
            result.await()
        }
        if (fetched != null) return fetched
        return if (result.complete(null)) null else result.await()
    }

    companion object {
        val DEFAULT_FETCH_TIMEOUT: Duration = 6000.milliseconds
    }
}
