package zero.friends.gostopcalculator

import android.app.Application
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber
import zero.friends.data.di.create
import zero.friends.data.source.initAssetContext
import zero.friends.data.source.initDatabaseContext
import zero.friends.data.source.preference.initPreferenceContext
import zero.friends.domain.usecase.calculate.audit.CalculationAuditReporterRegistry
import zero.friends.gostopcalculator.ads.AndroidNativeAdSlotProvider
import zero.friends.gostopcalculator.analytics.AndroidFirebaseAnalyticsTracker
import zero.friends.gostopcalculator.audit.AndroidCrashlyticsCalculationAuditReporter
import zero.friends.gostopcalculator.di.AndroidAppComponent
import zero.friends.gostopcalculator.di.AppComponent
import zero.friends.gostopcalculator.di.create
import zero.friends.gostopcalculator.di.createAppComponent
import zero.friends.gostopcalculator.review.PlayInAppReviewLauncher
import zero.friends.gostopcalculator.ui.ads.NativeAdSlotProviderRegistry
import zero.friends.gostopcalculator.update.AndroidForceUpdateGateway
import zero.friends.gostopcalculator.util.ApplicationContextProvider
import zero.friends.gostopcalculator.util.analytics.AnalyticsTrackerRegistry
import zero.friends.gostopcalculator.util.review.InAppReviewLauncherRegistry
import zero.friends.gostopcalculator.util.update.ForceUpdateGatewayRegistry

class GoStopApplication : Application() {

    lateinit var appComponent: AppComponent
        private set

    lateinit var androidAppComponent: AndroidAppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        initDatabaseContext(this)
        initAssetContext(this)
        initPreferenceContext(this)
        ApplicationContextProvider.init(this)


        appComponent = createAppComponent()
        androidAppComponent = AndroidAppComponent::class.create(appComponent.dataComponent)

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = !BuildConfig.DEBUG

        CalculationAuditReporterRegistry.install(
            AndroidCrashlyticsCalculationAuditReporter(
                isCrashlyticsEnabled = !BuildConfig.DEBUG,
                appVersionName = BuildConfig.VERSION_NAME,
                appVersionCode = BuildConfig.VERSION_CODE,
            )
        )

        InAppReviewLauncherRegistry.install(
            PlayInAppReviewLauncher(
                application = this,
                netWorkChecker = androidAppComponent.netWorkChecker,
                isAdShowing = {
                    androidAppComponent.isShowingAdNow() ||
                        appComponent.forceUpdateCoordinator.uiState.value.isUpdateRequired
                },
            )
        )

        ForceUpdateGatewayRegistry.install(AndroidForceUpdateGateway(this))
        AnalyticsTrackerRegistry.install(AndroidFirebaseAnalyticsTracker(this))
        NativeAdSlotProviderRegistry.install(AndroidNativeAdSlotProvider(androidAppComponent.netWorkChecker))
    }

    companion object {
        lateinit var instance: GoStopApplication
            private set
    }
}
