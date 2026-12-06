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

    private companion object {
        const val KEY_COMPLETED_ROUND_COUNT = "COMPLETED_ROUND_COUNT"
        const val KEY_LAST_REVIEW_REQUESTED_AT_MILLIS = "LAST_REVIEW_REQUESTED_AT_MILLIS"
    }

}
