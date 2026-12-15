package zero.friends.gostopcalculator.util.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import zero.friends.domain.preference.AppPreference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class ForceUpdateCoordinatorTest {

    private class FakeAppPreference(
        var cachedMinBuild: Long = 0L,
        var cachedStoreUrl: String = "",
        var throwOnCacheAccess: Boolean = false,
    ) : AppPreference {
        override fun setFirstStart() = Unit
        override fun isFistStart(): Boolean = false
        override fun getCompletedRoundCount(): Int = 0
        override fun incrementCompletedRoundCount(): Int = 0
        override fun getLastReviewRequestedAtMillis(): Long = 0L
        override fun setLastReviewRequestedAtMillis(timestampMillis: Long) = Unit

        override fun getCachedMinRequiredBuild(): Long {
            if (throwOnCacheAccess) error("cache read failed")
            return cachedMinBuild
        }

        override fun setCachedMinRequiredBuild(buildNumber: Long) {
            if (throwOnCacheAccess) error("cache write failed")
            cachedMinBuild = buildNumber
        }

        override fun getCachedForceUpdateStoreUrl(): String {
            if (throwOnCacheAccess) error("cache url read failed")
            return cachedStoreUrl
        }

        override fun setCachedForceUpdateStoreUrl(storeUrl: String) {
            if (throwOnCacheAccess) error("cache url write failed")
            cachedStoreUrl = storeUrl
        }
    }

    private class FakeForceUpdateGateway(
        var currentBuild: Long = 25L,
        var disabledForTesting: Boolean = false,
        var storedActivatedConfig: ForceUpdateConfig? = null,
        var fetchedConfig: ForceUpdateConfig? = null,
        var completeFetchAutomatically: Boolean = true,
        var throwOnFetch: Boolean = false,
        var openStoreResult: Boolean = true,
        var throwOnOpenStore: Boolean = false,
    ) : ForceUpdateGateway {
        var fetchCalls: Int = 0
            private set
        var lastForceRefresh: Boolean? = null
            private set
        private var pendingCallback: ((ForceUpdateConfig?) -> Unit)? = null
        val openedUrls = mutableListOf<String>()
        val logs = mutableListOf<String>()

        override fun currentBuildNumber(): Long = currentBuild
        override fun isDisabledForTesting(): Boolean = disabledForTesting
        override fun getActivatedConfig(): ForceUpdateConfig? = storedActivatedConfig

        override fun fetchConfig(
            forceRefresh: Boolean,
            onComplete: (ForceUpdateConfig?) -> Unit,
        ) {
            fetchCalls += 1
            lastForceRefresh = forceRefresh
            if (throwOnFetch) error("fetch failed")
            if (completeFetchAutomatically) {
                onComplete(fetchedConfig)
            } else {
                pendingCallback = onComplete
            }
        }

        fun completePendingFetch(config: ForceUpdateConfig?) {
            pendingCallback?.invoke(config)
            pendingCallback = null
        }

        override fun openStore(storeUrl: String): Boolean {
            if (throwOnOpenStore) error("store launch failed")
            openedUrls += storeUrl
            return openStoreResult
        }

        override fun logDebug(message: String) {
            logs += message
        }
    }

    @Test
    fun `최소 빌드 번호가 0이거나 음수 또는 현재 빌드 이하이면 강제 업데이트를 요구하지 않는다`() = runTest {
        val pref = FakeAppPreference()
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            fetchedConfig = ForceUpdateConfig(minRequiredBuild = -5L, storeUrl = "market://details?id=app"),
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway)

        assertFalse(coordinator.checkForUpdate())
        assertFalse(coordinator.uiState.value.isUpdateRequired)
        assertEquals(0L, pref.cachedMinBuild)

        gateway.fetchedConfig = ForceUpdateConfig(minRequiredBuild = 25L, storeUrl = "market://details?id=app")
        assertFalse(coordinator.checkForUpdate())
        assertFalse(coordinator.uiState.value.isUpdateRequired)
        assertEquals(25L, pref.cachedMinBuild)
    }

    @Test
    fun `현재 빌드 번호가 0 이하이면 영구 차단을 막기 위해 Fail-Open으로 동작한다`() = runTest {
        val pref = FakeAppPreference(cachedMinBuild = 30L, cachedStoreUrl = "itms-apps://apps.apple.com/app/id1")
        val gateway = FakeForceUpdateGateway(
            currentBuild = 0L,
            fetchedConfig = ForceUpdateConfig(minRequiredBuild = 30L, storeUrl = "itms-apps://apps.apple.com/app/id1"),
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway)

        assertFalse(coordinator.checkForUpdate())
        assertFalse(coordinator.uiState.value.isUpdateRequired)
        assertEquals(0, gateway.fetchCalls)
    }

    @Test
    fun `현재 빌드가 최소 빌드보다 작고 스토어 URL이 유효하면 강제 업데이트가 활성화되고 캐시에 저장된다`() = runTest {
        val pref = FakeAppPreference()
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            fetchedConfig = ForceUpdateConfig(minRequiredBuild = 26L, storeUrl = "market://details?id=app"),
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway)

        assertTrue(coordinator.checkForUpdate())
        assertFalse(gateway.lastForceRefresh ?: true)
        assertTrue(coordinator.uiState.value.isUpdateRequired)
        assertEquals("market://details?id=app", coordinator.uiState.value.storeUrl)
        assertEquals(26L, pref.cachedMinBuild)
        assertEquals("market://details?id=app", pref.cachedStoreUrl)

        coordinator.onUpdateClick()
        assertEquals(listOf("market://details?id=app"), gateway.openedUrls)
    }

    @Test
    fun `iOS App Store ID가 비어 있어 storeUrl이 공백이면 최소 빌드가 높아도 안전하게 차단하지 않는다`() = runTest {
        val pref = FakeAppPreference(cachedStoreUrl = "itms-apps://apps.apple.com/app/id1")
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            fetchedConfig = ForceUpdateConfig(minRequiredBuild = 30L, storeUrl = ""),
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway)

        assertFalse(coordinator.checkForUpdate())
        assertFalse(coordinator.uiState.value.isUpdateRequired)
        assertEquals(30L, pref.cachedMinBuild)
        assertEquals("", pref.cachedStoreUrl)
    }

    @Test
    fun `차단 이력이 없는 상태에서 오프라인이나 타임아웃이면 Fail-Open으로 차단하지 않는다`() = runTest {
        val pref = FakeAppPreference(cachedMinBuild = 0L)
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            storedActivatedConfig = ForceUpdateConfig(minRequiredBuild = 0L, storeUrl = "market://details?id=app"),
            completeFetchAutomatically = false,
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway, fetchTimeout = 200.milliseconds)

        val deferred = async { coordinator.checkForUpdate() }
        runCurrent()
        advanceTimeBy(200.milliseconds)
        runCurrent()

        assertFalse(deferred.await())
        assertFalse(coordinator.uiState.value.isUpdateRequired)
    }

    @Test
    fun `이미 차단된 기기는 콜드스타트에서 네트워크 대기 전에 즉시 선차단되고, 활성화 설정이 유실되어도 캐시 URL로 차단을 유지한다`() = runTest {
        val pref = FakeAppPreference(
            cachedMinBuild = 26L,
            cachedStoreUrl = "itms-apps://apps.apple.com/app/id999",
        )
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            storedActivatedConfig = null,
            completeFetchAutomatically = false,
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway, fetchTimeout = 500.milliseconds)

        val deferred = async { coordinator.checkForUpdate() }
        runCurrent()

        // 원격 응답 대기 중에도 즉시 선차단 상태이며 forceRefresh = true로 요청해야 함
        assertTrue(coordinator.uiState.value.isUpdateRequired)
        assertEquals("itms-apps://apps.apple.com/app/id999", coordinator.uiState.value.storeUrl)
        assertTrue(gateway.lastForceRefresh ?: false)

        // 타임아웃 후에도 cachedMinBuild(26) > storedActivatedConfig(null) & cachedStoreUrl로 차단 유지
        advanceTimeBy(500.milliseconds)
        runCurrent()
        assertTrue(deferred.await())
        assertTrue(coordinator.uiState.value.isUpdateRequired)
        assertEquals("itms-apps://apps.apple.com/app/id999", coordinator.uiState.value.storeUrl)

        // 사용자가 v26으로 업데이트하면 오프라인에서도 즉시 해제
        gateway.currentBuild = 26L
        assertFalse(coordinator.checkForUpdate())
        assertFalse(coordinator.uiState.value.isUpdateRequired)
    }

    @Test
    fun `원격에서 최소 빌드를 0으로 롤백하면 차단 상태 재검사 시 forceRefresh로 즉시 반영되고 해제된다`() = runTest {
        val pref = FakeAppPreference(cachedMinBuild = 26L, cachedStoreUrl = "market://details?id=app")
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            fetchedConfig = ForceUpdateConfig(minRequiredBuild = 0L, storeUrl = "market://details?id=app"),
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway)

        assertFalse(coordinator.checkForUpdate())
        assertTrue(gateway.lastForceRefresh ?: false)
        assertFalse(coordinator.uiState.value.isUpdateRequired)
        assertEquals(0L, pref.cachedMinBuild)
    }

    @Test
    fun `테스트 실행 인자로 비활성화되어 있으면 원격 Fetch 없이 false를 반환한다`() = runTest {
        val pref = FakeAppPreference(cachedMinBuild = 99L, cachedStoreUrl = "itms-apps://apps.apple.com/app/id1")
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            disabledForTesting = true,
            fetchedConfig = ForceUpdateConfig(minRequiredBuild = 99L, storeUrl = "itms-apps://apps.apple.com/app/id1"),
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway)

        assertFalse(coordinator.checkForUpdate())
        assertFalse(coordinator.uiState.value.isUpdateRequired)
        assertEquals(0, gateway.fetchCalls)
    }

    @Test
    fun `fetchConfig 예외와 openStore 예외가 격리되고, 동시 호출은 1회 fetch를 공유하며 첫 호출자가 취소되어도 다음 호출자가 이어받는다`() = runTest {
        val pref = FakeAppPreference(throwOnCacheAccess = true)
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            throwOnFetch = true,
            throwOnOpenStore = true,
            storedActivatedConfig = ForceUpdateConfig(minRequiredBuild = 30L, storeUrl = "market://details?id=app"),
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway)

        assertTrue(coordinator.checkForUpdate())
        coordinator.onUpdateClick()
        assertTrue(gateway.logs.any { it.contains("openStore failed") })

        // 동시 중복 호출 시 1회 fetch 결과를 모두 공유
        val sharedGateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            completeFetchAutomatically = false,
        )
        val sharedCoordinator = ForceUpdateCoordinator(
            FakeAppPreference(),
            sharedGateway,
            fetchTimeout = 500.milliseconds,
        )
        val results = coroutineScope {
            val first = async { sharedCoordinator.checkForUpdate() }
            val second = async { sharedCoordinator.checkForUpdate() }
            runCurrent()
            assertEquals(1, sharedGateway.fetchCalls)
            sharedGateway.completePendingFetch(
                ForceUpdateConfig(minRequiredBuild = 26L, storeUrl = "market://details?id=app")
            )
            listOf(first.await(), second.await())
        }
        assertEquals(listOf(true, true), results)

        // 첫 호출자가 스플래시 종료 등으로 취소되면 두 번째 대기 호출자가 이어서 완료
        val takeoverGateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            completeFetchAutomatically = false,
        )
        val takeoverCoordinator = ForceUpdateCoordinator(
            FakeAppPreference(),
            takeoverGateway,
            fetchTimeout = 500.milliseconds,
        )
        val owner = async { takeoverCoordinator.checkForUpdate() }
        val follower = async { takeoverCoordinator.checkForUpdate() }
        runCurrent()
        assertEquals(1, takeoverGateway.fetchCalls)

        owner.cancel()
        runCurrent()
        assertFailsWith<CancellationException> { owner.await() }
        assertEquals(2, takeoverGateway.fetchCalls)

        takeoverGateway.completePendingFetch(
            ForceUpdateConfig(minRequiredBuild = 28L, storeUrl = "market://details?id=app")
        )
        runCurrent()
        assertTrue(follower.await())
        assertTrue(takeoverCoordinator.uiState.value.isUpdateRequired)
    }

    @Test
    fun `타임아웃 이후 늦게 도착한 fetchConfig 결과도 상태와 캐시에 즉시 반영된다`() = runTest {
        val pref = FakeAppPreference(cachedMinBuild = 0L)
        val gateway = FakeForceUpdateGateway(
            currentBuild = 25L,
            completeFetchAutomatically = false,
        )
        val coordinator = ForceUpdateCoordinator(pref, gateway, fetchTimeout = 200.milliseconds)

        val deferred = async { coordinator.checkForUpdate() }
        runCurrent()
        advanceTimeBy(200.milliseconds)
        runCurrent()

        assertFalse(deferred.await())
        assertFalse(coordinator.uiState.value.isUpdateRequired)

        // 타임아웃 직후 늦게 응답 도착 -> 즉시 차단 UI와 캐시 반영
        gateway.completePendingFetch(
            ForceUpdateConfig(minRequiredBuild = 26L, storeUrl = "market://details?id=app")
        )
        assertTrue(coordinator.uiState.value.isUpdateRequired)
        assertEquals("market://details?id=app", coordinator.uiState.value.storeUrl)
        assertEquals(26L, pref.cachedMinBuild)
        assertEquals("market://details?id=app", pref.cachedStoreUrl)
    }
}
