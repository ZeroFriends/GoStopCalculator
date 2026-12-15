package zero.friends.gostopcalculator.util.analytics

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnalyticsTrackerTest {

    private class FakeAnalyticsTracker(
        var throwOnLog: Boolean = false,
    ) : AnalyticsTracker {
        val loggedEvents = mutableListOf<Pair<String, String>>()

        override fun logScreenView(screenName: String, screenClass: String) {
            if (throwOnLog) error("analytics failure")
            loggedEvents += screenName to screenClass
        }
    }

    @BeforeTest
    fun setUp() {
        AnalyticsTrackerRegistry.reset()
    }

    @AfterTest
    fun tearDown() {
        AnalyticsTrackerRegistry.reset()
    }

    @Test
    fun `연속으로 동일한 screenName과 screenClass가 들어오면 중복 기록을 막고, 다른 화면 경유 후 복귀하면 다시 기록한다`() {
        val tracker = FakeAnalyticsTracker()
        AnalyticsTrackerRegistry.install(tracker)

        assertTrue(AnalyticsTrackerRegistry.trackScreenViewIfChanged(GoStopScreenName.HISTORY, "HistoryScreen"))
        assertFalse(AnalyticsTrackerRegistry.trackScreenViewIfChanged(GoStopScreenName.HISTORY, "HistoryScreen"))
        assertTrue(AnalyticsTrackerRegistry.trackScreenViewIfChanged(GoStopScreenName.BOARD_MAIN, "BoardScreen"))
        assertTrue(AnalyticsTrackerRegistry.trackScreenViewIfChanged(GoStopScreenName.HISTORY, "HistoryScreen"))

        assertEquals(
            listOf(
                GoStopScreenName.HISTORY to "HistoryScreen",
                GoStopScreenName.BOARD_MAIN to "BoardScreen",
                GoStopScreenName.HISTORY to "HistoryScreen",
            ),
            tracker.loggedEvents,
        )

        // 새 tracker 재등록 시 이전 중복 키가 초기화되어 동일 화면도 다시 기록된다
        val nextTracker = FakeAnalyticsTracker()
        AnalyticsTrackerRegistry.install(nextTracker)
        assertTrue(AnalyticsTrackerRegistry.trackScreenViewIfChanged(GoStopScreenName.HISTORY, "HistoryScreen"))
        assertEquals(listOf(GoStopScreenName.HISTORY to "HistoryScreen"), nextTracker.loggedEvents)
    }

    @Test
    fun `공백 screenName은 무시하고, screenClass가 비어 있으면 trimmed screenName으로 대체한다`() {
        val tracker = FakeAnalyticsTracker()
        AnalyticsTrackerRegistry.install(tracker)

        assertFalse(AnalyticsTrackerRegistry.trackScreenViewIfChanged("   ", "HistoryScreen"))
        assertTrue(AnalyticsTrackerRegistry.trackScreenViewIfChanged("  ${GoStopScreenName.MANUAL}  ", "   "))

        assertEquals(
            listOf(GoStopScreenName.MANUAL to GoStopScreenName.MANUAL),
            tracker.loggedEvents,
        )
    }

    @Test
    fun `AnalyticsTracker 구현체에서 예외가 발생해도 크래시 없이 격리된다`() {
        val tracker = FakeAnalyticsTracker(throwOnLog = true)
        AnalyticsTrackerRegistry.install(tracker)

        assertTrue(AnalyticsTrackerRegistry.trackScreenViewIfChanged(GoStopScreenName.BOARD_MAIN, "BoardScreen"))
        assertFalse(AnalyticsTrackerRegistry.trackScreenViewIfChanged(GoStopScreenName.BOARD_MAIN, "BoardScreen"))
    }

    @Test
    fun `GoStopScreenName의 15개 화면 이름은 모두 공백이 아니고 중복되지 않는다`() {
        val allNames = listOf(
            GoStopScreenName.HISTORY,
            GoStopScreenName.GUIDE_ONBOARDING,
            GoStopScreenName.PLAYER_SETUP,
            GoStopScreenName.RULE_SETUP,
            GoStopScreenName.BOARD_MAIN,
            GoStopScreenName.PREPARE_ROUND,
            GoStopScreenName.SCORE_SELLING,
            GoStopScreenName.SCORE_SCORING,
            GoStopScreenName.SCORE_WINNER,
            GoStopScreenName.SCORE_LOSER,
            GoStopScreenName.SELLING_INFO_MODAL,
            GoStopScreenName.ROUND_DETAIL,
            GoStopScreenName.FINAL_CALCULATE,
            GoStopScreenName.RULE_LOG,
            GoStopScreenName.MANUAL,
        )

        assertEquals(15, allNames.size)
        assertTrue(allNames.all { it.isNotBlank() })
        assertEquals(15, allNames.toSet().size)
    }
}
