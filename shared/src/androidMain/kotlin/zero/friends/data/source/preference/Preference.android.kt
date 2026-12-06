package zero.friends.data.source.preference

import android.content.Context
import android.content.Context.MODE_PRIVATE
import androidx.core.content.edit
import zero.friends.domain.preference.AppPreference

private lateinit var preferenceContext: Context

fun initPreferenceContext(context: Context) {
    preferenceContext = context.applicationContext
}

actual class Preference actual constructor() : AppPreference {
    private val preferences by lazy {
        preferenceContext.getSharedPreferences("app_preference", MODE_PRIVATE)
    }

    actual override fun setFirstStart() {
        preferences.edit {
            putBoolean("IS_FIRST_START", false)
        }
    }

    actual override fun isFistStart(): Boolean {
        return preferences.getBoolean("IS_FIRST_START", true)
    }

    actual override fun getCompletedRoundCount(): Int {
        return preferences.getInt(KEY_COMPLETED_ROUND_COUNT, 0).coerceAtLeast(0)
    }

    actual override fun incrementCompletedRoundCount(): Int {
        return synchronized(this) {
            val next = getCompletedRoundCount() + 1
            preferences.edit {
                putInt(KEY_COMPLETED_ROUND_COUNT, next)
            }
            next
        }
    }

    actual override fun getLastReviewRequestedAtMillis(): Long {
        return preferences.getLong(KEY_LAST_REVIEW_REQUESTED_AT_MILLIS, 0L).coerceAtLeast(0L)
    }

    actual override fun setLastReviewRequestedAtMillis(timestampMillis: Long) {
        preferences.edit {
            putLong(KEY_LAST_REVIEW_REQUESTED_AT_MILLIS, timestampMillis.coerceAtLeast(0L))
        }
    }

    private companion object {
        const val KEY_COMPLETED_ROUND_COUNT = "COMPLETED_ROUND_COUNT"
        const val KEY_LAST_REVIEW_REQUESTED_AT_MILLIS = "LAST_REVIEW_REQUESTED_AT_MILLIS"
    }

}
