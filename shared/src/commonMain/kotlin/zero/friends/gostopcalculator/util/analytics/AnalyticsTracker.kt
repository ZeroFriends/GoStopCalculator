package zero.friends.gostopcalculator.util.analytics

import kotlin.concurrent.Volatile
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

object GoStopScreenName {
    const val HISTORY = "history"
    const val GUIDE_ONBOARDING = "guide_onboarding"
    const val PLAYER_SETUP = "player_setup"
    const val RULE_SETUP = "rule_setup"
    const val BOARD_MAIN = "board_main"
    const val PREPARE_ROUND = "prepare_round"
    const val SCORE_SELLING = "score_selling"
    const val SCORE_SCORING = "score_scoring"
    const val SCORE_WINNER = "score_winner"
    const val SCORE_LOSER = "score_loser"
    const val SELLING_INFO_MODAL = "selling_info_modal"
    const val ROUND_DETAIL = "round_detail"
    const val FINAL_CALCULATE = "final_calculate"
    const val RULE_LOG = "rule_log"
    const val MANUAL = "manual"
}

interface AnalyticsTracker {
    fun logScreenView(screenName: String, screenClass: String)
}

object NoOpAnalyticsTracker : AnalyticsTracker {
    override fun logScreenView(screenName: String, screenClass: String) = Unit
}

@OptIn(ExperimentalAtomicApi::class)
object AnalyticsTrackerRegistry {
    @Volatile
    private var delegate: AnalyticsTracker = NoOpAnalyticsTracker

    private val lastLoggedScreenKey = AtomicReference<String?>(null)

    fun install(tracker: AnalyticsTracker) {
        delegate = tracker
        lastLoggedScreenKey.store(null)
    }

    fun reset() {
        delegate = NoOpAnalyticsTracker
        lastLoggedScreenKey.store(null)
    }

    fun current(): AnalyticsTracker = delegate

    fun trackScreenViewIfChanged(
        screenName: String,
        screenClass: String = screenName,
    ): Boolean {
        val normalizedName = screenName.trim()
        if (normalizedName.isEmpty()) return false
        val normalizedClass = screenClass.trim().ifEmpty { normalizedName }
        val key = "$normalizedName|$normalizedClass"
        val previousKey = lastLoggedScreenKey.exchange(key)
        if (previousKey == key) return false
        runCatching {
            delegate.logScreenView(normalizedName, normalizedClass)
        }
        return true
    }
}
