package zero.friends.domain.preference

interface AppPreference {
    fun setFirstStart()
    fun isFistStart(): Boolean
    fun getCompletedRoundCount(): Int
    fun incrementCompletedRoundCount(): Int
    fun getLastReviewRequestedAtMillis(): Long
    fun setLastReviewRequestedAtMillis(timestampMillis: Long)
    fun getCachedMinRequiredBuild(): Long
    fun setCachedMinRequiredBuild(buildNumber: Long)
    fun getCachedForceUpdateStoreUrl(): String
    fun setCachedForceUpdateStoreUrl(storeUrl: String)
}