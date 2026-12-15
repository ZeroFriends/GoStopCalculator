package zero.friends.data.source.preference

import zero.friends.domain.preference.AppPreference

expect class Preference() : AppPreference {
    override fun setFirstStart()
    override fun isFistStart(): Boolean
    override fun getCompletedRoundCount(): Int
    override fun incrementCompletedRoundCount(): Int
    override fun getLastReviewRequestedAtMillis(): Long
    override fun setLastReviewRequestedAtMillis(timestampMillis: Long)
    override fun getCachedMinRequiredBuild(): Long
    override fun setCachedMinRequiredBuild(buildNumber: Long)
    override fun getCachedForceUpdateStoreUrl(): String
    override fun setCachedForceUpdateStoreUrl(storeUrl: String)
}



