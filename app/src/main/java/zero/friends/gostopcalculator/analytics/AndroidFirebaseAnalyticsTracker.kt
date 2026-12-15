package zero.friends.gostopcalculator.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import zero.friends.gostopcalculator.util.analytics.AnalyticsTracker
import zero.friends.gostopcalculator.util.log

class AndroidFirebaseAnalyticsTracker(
    context: Context,
) : AnalyticsTracker {

    private val firebaseAnalytics by lazy {
        FirebaseAnalytics.getInstance(context.applicationContext)
    }

    override fun logScreenView(screenName: String, screenClass: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
        }
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        log.d("[Analytics] screen_view name=$screenName, class=$screenClass")
    }
}
