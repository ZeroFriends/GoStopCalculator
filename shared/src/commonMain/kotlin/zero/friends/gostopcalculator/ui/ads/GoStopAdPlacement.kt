package zero.friends.gostopcalculator.ui.ads

/**
 * Enumerates all native ad placements approved in the UI design.
 */
enum class GoStopAdPlacement(val slotKey: String) {
    BOARD_IN_FEED("board_in_feed"),
    RESULT_TOP_IN_FEED("result_top_in_feed"),
    HISTORY_BOTTOM_DOCK("history_bottom_dock"),
    MANUAL_BOTTOM_DOCK("manual_bottom_dock"),
    RULE_LOG_BOTTOM_DOCK("rule_log_bottom_dock"),
    SELLING_LIST_FOOTER("selling_list_footer"),
    WINNER_LIST_FOOTER("winner_list_footer"),
}
