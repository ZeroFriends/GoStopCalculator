package zero.friends.data.source.preference

import platform.Foundation.NSLock
import platform.Foundation.NSUserDefaults
import zero.friends.domain.preference.AppPreference

actual class Preference actual constructor() : AppPreference {
    private val userDefaults = NSUserDefaults.standardUserDefaults
    private val countLock = NSLock()

    actual override fun setFirstStart() {
        userDefaults.setBool(false, forKey = "IS_FIRST_START")
    }

    actual override fun isFistStart(): Boolean {
        if (userDefaults.objectForKey("IS_FIRST_START") == null) {
            return true
        }
        return userDefaults.boolForKey("IS_FIRST_START")
    }

    actual override fun getCompletedRoundCount(): Int {
        return userDefaults.integerForKey(KEY_COMPLETED_ROUND_COUNT).toInt().coerceAtLeast(0)
    }

    actual override fun incrementCompletedRoundCount(): Int {
        countLock.lock()
        return try {
            val next = getCompletedRoundCount() + 1
            userDefaults.setInteger(next.toLong(), forKey = KEY_COMPLETED_ROUND_COUNT)
            next
        } finally {
            countLock.unlock()
        }
    }

    actual override fun getLastReviewRequestedAtMillis(): Long {
        return userDefaults.integerForKey(KEY_LAST_REVIEW_REQUESTED_AT_MILLIS).coerceAtLeast(0L)
    }

    actual override fun setLastReviewRequestedAtMillis(timestampMillis: Long) {
        userDefaults.setInteger(timestampMillis.coerceAtLeast(0L), forKey = KEY_LAST_REVIEW_REQUESTED_AT_MILLIS)
    }

    actual override fun getCachedMinRequiredBuild(): Long {
        return userDefaults.integerForKey(KEY_CACHED_MIN_REQUIRED_BUILD).coerceAtLeast(0L)
    }

    actual override fun setCachedMinRequiredBuild(buildNumber: Long) {
        userDefaults.setInteger(buildNumber.coerceAtLeast(0L), forKey = KEY_CACHED_MIN_REQUIRED_BUILD)
    }

    actual override fun getCachedForceUpdateStoreUrl(): String {
        return userDefaults.stringForKey(KEY_CACHED_FORCE_UPDATE_STORE_URL).orEmpty()
    }

    actual override fun setCachedForceUpdateStoreUrl(storeUrl: String) {
        userDefaults.setObject(storeUrl, forKey = KEY_CACHED_FORCE_UPDATE_STORE_URL)
    }

    private companion object {
        const val KEY_COMPLETED_ROUND_COUNT = "COMPLETED_ROUND_COUNT"
        const val KEY_LAST_REVIEW_REQUESTED_AT_MILLIS = "LAST_REVIEW_REQUESTED_AT_MILLIS"
        const val KEY_CACHED_MIN_REQUIRED_BUILD = "CACHED_MIN_REQUIRED_BUILD"
        const val KEY_CACHED_FORCE_UPDATE_STORE_URL = "CACHED_FORCE_UPDATE_STORE_URL"
    }

}
