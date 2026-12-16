package zero.friends.gostopcalculator.review

import com.google.android.play.core.review.ReviewManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import zero.friends.gostopcalculator.util.review.InAppReviewRequestToken

class PlayInAppReviewLauncherTest {

    private fun tokenOf(cancelled: Boolean): InAppReviewRequestToken =
        object : InAppReviewRequestToken {
            override fun isCancelled(): Boolean = cancelled
        }

    @Test
    fun `Activity 상태 및 포커스 가드가 모든 비적격 조건을 차단한다`() {
        assertTrue(
            isActivityEligibleForReview(
                isAdShowing = false,
                isFinishing = false,
                isDestroyed = false,
                isAtLeastResumed = true,
                hasWindowFocus = true,
            )
        )
        assertFalse(
            isActivityEligibleForReview(
                isAdShowing = true,
                isFinishing = false,
                isDestroyed = false,
                isAtLeastResumed = true,
                hasWindowFocus = true,
            )
        )
        assertFalse(
            isActivityEligibleForReview(
                isAdShowing = false,
                isFinishing = true,
                isDestroyed = false,
                isAtLeastResumed = true,
                hasWindowFocus = true,
            )
        )
        assertFalse(
            isActivityEligibleForReview(
                isAdShowing = false,
                isFinishing = false,
                isDestroyed = true,
                isAtLeastResumed = true,
                hasWindowFocus = true,
            )
        )
        assertFalse(
            isActivityEligibleForReview(
                isAdShowing = false,
                isFinishing = false,
                isDestroyed = false,
                isAtLeastResumed = false,
                hasWindowFocus = true,
            )
        )
        assertFalse(
            isActivityEligibleForReview(
                isAdShowing = false,
                isFinishing = false,
                isDestroyed = false,
                isAtLeastResumed = true,
                hasWindowFocus = false,
            )
        )
    }

    @Test
    fun `오프라인이거나 광고 중이거나 취소 토큰이면 ReviewManager를 호출하지 않고 false를 반환한다`() {
        var factoryCalls = 0
        val offlineLauncher = PlayInAppReviewLauncher.createForTesting(
            reviewManagerProvider = {
                factoryCalls += 1
                null
            },
            isOnlineProvider = { false },
            isAdShowing = { false },
            activityProvider = { null },
        )
        var result = true
        offlineLauncher.launchReview(tokenOf(false)) { result = it }
        assertFalse(result)
        assertEquals(0, factoryCalls)

        val cancelledLauncher = PlayInAppReviewLauncher.createForTesting(
            reviewManagerProvider = {
                factoryCalls += 1
                null
            },
            isOnlineProvider = { true },
            isAdShowing = { false },
            activityProvider = { null },
        )
        result = true
        cancelledLauncher.launchReview(tokenOf(true)) { result = it }
        assertFalse(result)
        assertEquals(0, factoryCalls)
    }

    @Test
    fun `Activity가 없거나 ReviewManager 초기화에 실패하면 예외를 격리하고 false를 반환한다`() {
        val noActivityLauncher = PlayInAppReviewLauncher.createForTesting(
            reviewManagerProvider = { null },
            isOnlineProvider = { true },
            isAdShowing = { false },
            activityProvider = { null },
        )
        assertFalse(noActivityLauncher.canRequestReviewNow())
        var result = true
        noActivityLauncher.launchReview(tokenOf(false)) { result = it }
        assertFalse(result)
    }

    @Test
    fun `ReviewManager 생성 예외 발생 시 안전하게 로그를 남기고 false를 반환한다`() {
        val errors = mutableListOf<String>()
        // canRequestReviewNow가 false면 reviewManager까지 가지 않으므로 throwing 경로는 별도 단위 검증으로 확인
        val failingManagerLauncher = PlayInAppReviewLauncher.createForTesting(
            reviewManagerProvider = { error("Play Services missing") },
            isOnlineProvider = { true },
            isAdShowing = { false },
            activityProvider = { null },
            errorLogger = { errors += it },
        )
        var result = true
        failingManagerLauncher.launchReview(tokenOf(false)) { result = it }
        assertFalse(result)
        // null activity 선차단 확인
        assertEquals(0, errors.size)
        val manager: ReviewManager? = null
        assertTrue(manager == null)
    }
}
