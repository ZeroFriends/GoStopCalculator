package zero.friends.gostopcalculator.util.review

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import zero.friends.domain.preference.AppPreference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class InAppReviewCoordinatorTest {

    private class FakeClock(
        var current: Instant = Instant.fromEpochMilliseconds(1_700_000_000_000L),
    ) : Clock {
        override fun now(): Instant = current

        fun advanceBy(duration: Duration) {
            current += duration
        }
    }

    private class FakeAppPreference(
        var completedRounds: Int = 0,
        var lastRequestedAtMillis: Long = 0L,
        var throwOnIncrement: Boolean = false,
    ) : AppPreference {
        override fun setFirstStart() = Unit
        override fun isFistStart(): Boolean = false
        override fun getCompletedRoundCount(): Int = completedRounds
        override fun incrementCompletedRoundCount(): Int {
            if (throwOnIncrement) error("pref write error")
            completedRounds += 1
            return completedRounds
        }

        override fun getLastReviewRequestedAtMillis(): Long = lastRequestedAtMillis
        override fun setLastReviewRequestedAtMillis(timestampMillis: Long) {
            lastRequestedAtMillis = timestampMillis
        }

        override fun getCachedMinRequiredBuild(): Long = 0L
        override fun setCachedMinRequiredBuild(buildNumber: Long) = Unit
        override fun getCachedForceUpdateStoreUrl(): String = ""
        override fun setCachedForceUpdateStoreUrl(storeUrl: String) = Unit
    }

    private class FakeInAppReviewLauncher(
        var online: Boolean = true,
        var canRequest: Boolean = true,
        var nextResult: Boolean = true,
        var completeAutomatically: Boolean = true,
        var throwOnLaunch: Boolean = false,
    ) : InAppReviewLauncher {
        var launchCount: Int = 0
            private set
        var lastToken: InAppReviewRequestToken? = null
            private set
        val logs = mutableListOf<String>()

        override fun isOnline(): Boolean = online
        override fun canRequestReviewNow(): Boolean = canRequest

        override fun launchReview(
            token: InAppReviewRequestToken,
            onComplete: (launched: Boolean) -> Unit,
        ) {
            launchCount += 1
            lastToken = token
            if (throwOnLaunch) error("launcher error")
            if (completeAutomatically) {
                onComplete(nextResult)
            }
        }

        override fun logDebug(message: String) {
            logs += message
        }
    }

    private fun createCoordinator(
        pref: FakeAppPreference = FakeAppPreference(),
        launcher: FakeInAppReviewLauncher = FakeInAppReviewLauncher(),
        clock: FakeClock = FakeClock(),
        settleDelay: Duration = Duration.ZERO,
        launchTimeout: Duration = 500.milliseconds,
    ): InAppReviewCoordinator = InAppReviewCoordinator(
        appPreference = pref,
        launcher = launcher,
        clock = clock,
        minCompletedRounds = 3,
        cooldown = 60.days,
        shareReturnWindow = 3.minutes,
        settleDelay = settleDelay,
        launchTimeout = launchTimeout,
    )

    @Test
    fun `1판과 2판 완료 후 결과 화면에서 보드로 복귀하면 리뷰를 요청하지 않는다`() = runTest {
        val pref = FakeAppPreference()
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(pref = pref, launcher = launcher)

        coordinator.onRoundCompleted()
        coordinator.onResultScreenEntered()
        assertFalse(coordinator.onBoardScreenVisible())

        coordinator.onRoundCompleted()
        coordinator.onResultScreenEntered()
        assertFalse(coordinator.onBoardScreenVisible())

        assertEquals(0, launcher.launchCount)
        assertEquals(0L, pref.lastRequestedAtMillis)
    }

    @Test
    fun `3판 완료 후 결과 화면에서 보드로 복귀하면 리뷰를 요청하고 타임스탬프를 저장한다`() = runTest {
        val clock = FakeClock()
        val pref = FakeAppPreference(completedRounds = 2)
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(pref = pref, launcher = launcher, clock = clock)

        coordinator.onRoundCompleted()
        assertEquals(3, pref.completedRounds)

        coordinator.onResultScreenEntered()
        assertTrue(coordinator.onBoardScreenVisible())

        assertEquals(1, launcher.launchCount)
        assertEquals(clock.now().toEpochMilliseconds(), pref.lastRequestedAtMillis)
    }

    @Test
    fun `60일 쿨다운 경과 전에는 스킵하고 60일 경과 후에는 다시 요청한다`() = runTest {
        val clock = FakeClock()
        val pref = FakeAppPreference(completedRounds = 3)
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(pref = pref, launcher = launcher, clock = clock)

        coordinator.onResultScreenEntered()
        assertTrue(coordinator.onBoardScreenVisible())
        assertEquals(1, launcher.launchCount)

        // 59일 경과 -> 스킵
        clock.advanceBy(59.days)
        coordinator.onResultScreenEntered()
        assertFalse(coordinator.onBoardScreenVisible())
        assertEquals(1, launcher.launchCount)

        // 추가로 1일(총 60일) 경과 -> 재요청
        clock.advanceBy(1.days)
        coordinator.onResultScreenEntered()
        assertTrue(coordinator.onBoardScreenVisible())
        assertEquals(2, launcher.launchCount)
    }

    @Test
    fun `시스템 시계가 과거로 역행해도 영구 쿨다운에 걸리지 않고 정상 요청된다`() = runTest {
        val clock = FakeClock()
        val pref = FakeAppPreference(
            completedRounds = 3,
            lastRequestedAtMillis = clock.now().toEpochMilliseconds() + 10.days.inWholeMilliseconds,
        )
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(pref = pref, launcher = launcher, clock = clock)

        coordinator.onResultScreenEntered()
        assertTrue(coordinator.onBoardScreenVisible())
        assertEquals(1, launcher.launchCount)
    }

    @Test
    fun `오프라인이거나 런처가 비활성이거나 실패하면 쿨다운을 소진하지 않는다`() = runTest {
        val pref = FakeAppPreference(completedRounds = 3)
        val launcher = FakeInAppReviewLauncher(online = false)
        val coordinator = createCoordinator(pref = pref, launcher = launcher)

        // 오프라인 -> 스킵 & 쿨다운 미저장
        coordinator.onResultScreenEntered()
        assertFalse(coordinator.onBoardScreenVisible())
        assertEquals(0L, pref.lastRequestedAtMillis)

        // 온라인이지만 canRequest = false -> 스킵 & 쿨다운 미저장
        launcher.online = true
        launcher.canRequest = false
        coordinator.onResultScreenEntered()
        assertFalse(coordinator.onBoardScreenVisible())
        assertEquals(0L, pref.lastRequestedAtMillis)

        // SDK 실패 -> 스킵 & 쿨다운 미저장
        launcher.canRequest = true
        launcher.nextResult = false
        coordinator.onResultScreenEntered()
        assertFalse(coordinator.onBoardScreenVisible())
        assertEquals(0L, pref.lastRequestedAtMillis)
        assertEquals(1, launcher.launchCount)

        // 정상 조건 복구 시 즉시 요청 가능
        launcher.nextResult = true
        coordinator.onResultScreenEntered()
        assertTrue(coordinator.onBoardScreenVisible())
        assertEquals(2, launcher.launchCount)
        assertTrue(pref.lastRequestedAtMillis > 0L)
    }

    @Test
    fun `settleDelay 전에는 비준비 상태여도 대기 후 준비 완료되면 정상 요청한다`() = runTest {
        val pref = FakeAppPreference(completedRounds = 0)
        val launcher = FakeInAppReviewLauncher(online = true, canRequest = false)
        val coordinator = createCoordinator(
            pref = pref,
            launcher = launcher,
            settleDelay = 600.milliseconds,
        )

        coordinator.onResultScreenEntered()
        coordinator.onShareSheetLaunchedAsync()

        val deferred = async { coordinator.onAppResumedAfterShare() }
        runCurrent()
        // Android onResume 직후/iOS dismiss 직후 canRequest=false였지만 settleDelay 중 true로 전환
        launcher.canRequest = true
        advanceTimeBy(600.milliseconds)
        runCurrent()

        assertTrue(deferred.await())
        assertEquals(1, launcher.launchCount)
        assertTrue(pref.lastRequestedAtMillis > 0L)
    }

    @Test
    fun `settleDelay 중 바텀시트나 다이얼로그가 열리면 보드 복귀 리뷰를 스킵한다`() = runTest {
        val pref = FakeAppPreference(completedRounds = 4)
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(
            pref = pref,
            launcher = launcher,
            settleDelay = 600.milliseconds,
        )
        var overlayOpen = false

        coordinator.onResultScreenEntered()
        val deferred = async {
            coordinator.onBoardScreenVisible(hasBlockingOverlay = { overlayOpen })
        }
        runCurrent()
        overlayOpen = true
        advanceTimeBy(600.milliseconds)
        runCurrent()

        assertFalse(deferred.await())
        assertEquals(0, launcher.launchCount)
    }

    @Test
    fun `정산 이미지 공유 완료 시 라운드 수가 0판이어도 즉시 리뷰를 요청한다`() = runTest {
        val pref = FakeAppPreference(completedRounds = 0)
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(pref = pref, launcher = launcher)

        assertTrue(coordinator.onShareCompleted())
        assertEquals(1, launcher.launchCount)

        // 이후 60일 내에는 보드 복귀 경로도 쿨다운 적용
        pref.completedRounds = 5
        coordinator.onResultScreenEntered()
        assertFalse(coordinator.onBoardScreenVisible())
        assertEquals(1, launcher.launchCount)
    }

    @Test
    fun `안드로이드 공유 복귀는 결과 화면 활성 상태와 3분 이내 복귀일 때만 요청된다`() = runTest {
        val clock = FakeClock()
        val pref = FakeAppPreference(completedRounds = 0)
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(pref = pref, launcher = launcher, clock = clock)

        // 결과 화면 이탈 상태 -> 스킵
        coordinator.onResultScreenEntered()
        coordinator.onShareSheetLaunchedAsync()
        coordinator.onResultScreenExited()
        assertFalse(coordinator.onAppResumedAfterShare())
        assertEquals(0, launcher.launchCount)

        // 4분 경과 후 복귀 -> 스킵
        coordinator.onResultScreenEntered()
        coordinator.onShareSheetLaunchedAsync()
        clock.advanceBy(4.minutes)
        assertFalse(coordinator.onAppResumedAfterShare())
        assertEquals(0, launcher.launchCount)

        // 결과 화면 활성 상태 + 1분 경과 복귀 -> 요청
        coordinator.onShareSheetLaunchedAsync()
        clock.advanceBy(1.minutes)
        assertTrue(coordinator.onAppResumedAfterShare())
        assertEquals(1, launcher.launchCount)
    }

    @Test
    fun `결과 화면을 거치지 않거나 초기화 호출 후에는 보드 진입 시 요청하지 않는다`() = runTest {
        val pref = FakeAppPreference(completedRounds = 5)
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(pref = pref, launcher = launcher)

        assertFalse(coordinator.onBoardScreenVisible())

        coordinator.onResultScreenEntered()
        coordinator.clearPendingReviewTriggers()
        assertFalse(coordinator.onBoardScreenVisible())
        assertEquals(0, launcher.launchCount)
    }

    @Test
    fun `launchReview 예외 발생 시 안전하게 실패 처리되고 락이 해제된다`() = runTest {
        val pref = FakeAppPreference(completedRounds = 3)
        val launcher = FakeInAppReviewLauncher(throwOnLaunch = true)
        val coordinator = createCoordinator(pref = pref, launcher = launcher)

        assertFalse(coordinator.onShareCompleted())
        assertEquals(1, launcher.launchCount)
        assertEquals(0L, pref.lastRequestedAtMillis)

        // 예외 복구 후 다음 요청 정상 실행
        launcher.throwOnLaunch = false
        assertTrue(coordinator.onShareCompleted())
        assertEquals(2, launcher.launchCount)
    }

    @Test
    fun `동시 중복 호출 차단, 타임아웃 및 코루틴 취소 시 취소 토큰 전파와 락 해제가 동작한다`() = runTest {
        val pref = FakeAppPreference(completedRounds = 3)
        val hangingLauncher = FakeInAppReviewLauncher(completeAutomatically = false)
        val coordinator = createCoordinator(
            pref = pref,
            launcher = hangingLauncher,
            settleDelay = 20.milliseconds,
            launchTimeout = 50.milliseconds,
        )

        // 타임아웃 발생 -> false 반환, 토큰 cancelled = true, 쿨다운 미저장, 락 해제
        assertFalse(coordinator.onShareCompleted())
        assertEquals(1, hangingLauncher.launchCount)
        assertTrue(hangingLauncher.lastToken?.isCancelled() == true)
        assertEquals(0L, pref.lastRequestedAtMillis)

        // 코루틴 취소 시에도 토큰 cancelled = true & 락 해제
        val job = launch {
            coordinator.onShareCompleted()
        }
        runCurrent()
        delay(30.milliseconds)
        runCurrent()
        job.cancel()
        runCurrent()
        assertTrue(hangingLauncher.lastToken?.isCancelled() == true)

        // 정상 응답으로 전환 후 동시 호출 -> Mutex로 1회만 실행
        hangingLauncher.completeAutomatically = true
        val results = coroutineScope {
            val first = async { coordinator.onShareCompleted() }
            val second = async { coordinator.onShareCompleted() }
            listOf(first.await(), second.await())
        }
        assertEquals(1, results.count { it })
        assertEquals(3, hangingLauncher.launchCount)
    }

    @Test
    fun `onRoundCompleted 중 선호도 저장 예외가 발생해도 크래시 없이 격리된다`() {
        val pref = FakeAppPreference(throwOnIncrement = true)
        val launcher = FakeInAppReviewLauncher()
        val coordinator = createCoordinator(pref = pref, launcher = launcher)

        coordinator.onRoundCompleted()
        assertEquals(0, pref.completedRounds)
        assertTrue(launcher.logs.any { it.contains("failed to increment round count") })
    }
}
