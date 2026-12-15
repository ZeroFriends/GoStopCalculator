package zero.friends.gostopcalculator.ads

import zero.friends.gostopcalculator.BuildConfig
import zero.friends.gostopcalculator.ui.ads.GoStopAdPlacement

internal const val GOOGLE_TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
internal const val GOOGLE_TEST_PUBLISHER_PREFIX = "ca-app-pub-3940256099942544/"

/**
 * Returns the configured BuildConfig native ad unit ID for the given [placement].
 */
internal fun configuredNativeAdUnitId(placement: GoStopAdPlacement): String =
    when (placement) {
        GoStopAdPlacement.BOARD_IN_FEED -> BuildConfig.NATIVE_AD_UNIT_ID_BOARD
        GoStopAdPlacement.RESULT_TOP_IN_FEED -> BuildConfig.NATIVE_AD_UNIT_ID_RESULT
        GoStopAdPlacement.HISTORY_BOTTOM_DOCK -> BuildConfig.NATIVE_AD_UNIT_ID_HISTORY
        GoStopAdPlacement.MANUAL_BOTTOM_DOCK,
        GoStopAdPlacement.RULE_LOG_BOTTOM_DOCK -> BuildConfig.NATIVE_AD_UNIT_ID_MANUAL_RULE
        GoStopAdPlacement.SELLING_LIST_FOOTER -> BuildConfig.NATIVE_AD_UNIT_ID_SELLING
        GoStopAdPlacement.WINNER_LIST_FOOTER -> BuildConfig.NATIVE_AD_UNIT_ID_WINNER
    }

/**
 * Resolves the effective native ad unit ID for the active build/toggle state, returning null
 * when native ads must remain hidden (e.g., Debug `Ad OFF` or unconfigured Release builds).
 */
internal fun resolveEffectiveNativeAdUnitId(
    isDebugBuild: Boolean,
    isDebugAdEnabled: Boolean,
    configuredAdUnitId: String,
): String? {
    val normalized = configuredAdUnitId.trim()
    if (isDebugBuild) {
        if (!isDebugAdEnabled) return null
        return normalized.ifEmpty { GOOGLE_TEST_NATIVE_AD_UNIT_ID }
    }
    if (normalized.isEmpty()) return null
    if (normalized.startsWith(GOOGLE_TEST_PUBLISHER_PREFIX, ignoreCase = true)) return null
    return normalized
}
