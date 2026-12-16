package zero.friends.gostopcalculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import zero.friends.gostopcalculator.ads.IosInterstitialAdLauncherRegistry
import zero.friends.gostopcalculator.di.AppComponent
import zero.friends.gostopcalculator.di.createAppComponent
import zero.friends.gostopcalculator.navigation.AppNavigator
import zero.friends.gostopcalculator.navigation.LocalNativeTopBarHeight
import zero.friends.gostopcalculator.navigation.LocalNativeTopBarUpdater
import zero.friends.gostopcalculator.navigation.LocalScreenVisible
import zero.friends.gostopcalculator.navigation.LocalUseNativeNavigation
import zero.friends.gostopcalculator.navigation.NativeNavCommand
import zero.friends.gostopcalculator.navigation.NativePopTarget
import zero.friends.gostopcalculator.navigation.NativeTopBarConfig
import zero.friends.gostopcalculator.navigation.Route
import zero.friends.gostopcalculator.navigation.RouteScreenContent
import zero.friends.gostopcalculator.navigation.ScreenVisibilityProvider
import zero.friends.gostopcalculator.theme.GoStopTheme
import zero.friends.gostopcalculator.ui.common.ForceUpdateFullScreenOverlay

internal val sharedAppComponent: AppComponent by lazy { createAppComponent() }

class NativeInsetController {
    internal var topInsetPt by mutableStateOf(0f)

    fun updateTopInset(points: Float) {
        if (topInsetPt != points) {
            topInsetPt = points
        }
    }
}

class NativeVisibilityController {
    internal var isVisible by mutableStateOf(false)

    fun updateVisible(visible: Boolean) {
        if (isVisible != visible) {
            isVisible = visible
        }
    }
}

@Suppress("unused")
fun MainViewController(): UIViewController = ComposeUIViewController(
    configure = {
        enforceStrictPlistSanityCheck = false
        onFocusBehavior = OnFocusBehavior.DoNothing
    }
) {
    AppNavigator(
        appComponent = sharedAppComponent,
        showDebugAdToggle = isIosDebugBuild,
        onShowAd = { onCompleted ->
            IosInterstitialAdLauncherRegistry.current().showAd(onCompleted)
        },
        shouldGateOfflineAd = { false },
    )
}

@Suppress("unused")
fun RootViewController(
    visibilityController: NativeVisibilityController,
    onNavigate: (NativeNavCommand) -> Unit,
): UIViewController = ComposeUIViewController(
    configure = {
        enforceStrictPlistSanityCheck = false
        onFocusBehavior = OnFocusBehavior.DoNothing
    }
) {
    CompositionLocalProvider(
        LocalScreenVisible provides visibilityController.isVisible,
    ) {
        AppNavigator(
            appComponent = sharedAppComponent,
            showDebugAdToggle = isIosDebugBuild,
            onShowAd = { onCompleted ->
                IosInterstitialAdLauncherRegistry.current().showAd(onCompleted)
            },
            shouldGateOfflineAd = { false },
            onNativeNavigate = onNavigate,
            showForceUpdateDialog = false,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Suppress("unused")
fun ForceUpdateViewController(): UIViewController = ComposeUIViewController(
    configure = {
        opaque = false
        enforceStrictPlistSanityCheck = false
        onFocusBehavior = OnFocusBehavior.DoNothing
    }
) {
    GoStopTheme(backgroundColor = Color.Transparent) {
        ForceUpdateFullScreenOverlay(
            onUpdateClick = {
                sharedAppComponent.forceUpdateCoordinator.onUpdateClick()
            },
        )
    }
}

@Suppress("unused")
fun ScreenViewController(
    route: Route,
    insetController: NativeInsetController,
    visibilityController: NativeVisibilityController,
    onNavigate: (NativeNavCommand) -> Unit,
    onGoBack: () -> Unit,
    onUpdateTopBar: (NativeTopBarConfig) -> Unit,
): UIViewController = ComposeUIViewController(
    configure = {
        enforceStrictPlistSanityCheck = false
        onFocusBehavior = OnFocusBehavior.DoNothing
    }
) {
    SingleScreenApp(
        route = route,
        appComponent = sharedAppComponent,
        insetController = insetController,
        visibilityController = visibilityController,
        onNavigate = { targetRoute, popTarget, inclusive ->
            onNavigate(
                NativeNavCommand(
                    route = targetRoute,
                    popTarget = popTarget,
                    popInclusive = inclusive,
                    expectedRoute = route,
                )
            )
        },
        onGoBack = onGoBack,
        onUpdateTopBar = onUpdateTopBar,
    )
}

@Composable
private fun SingleScreenApp(
    route: Route,
    appComponent: AppComponent,
    insetController: NativeInsetController,
    visibilityController: NativeVisibilityController,
    onNavigate: (Route, NativePopTarget, Boolean) -> Unit,
    onGoBack: () -> Unit,
    onUpdateTopBar: (NativeTopBarConfig) -> Unit,
) {
    CompositionLocalProvider(
        LocalUseNativeNavigation provides true,
        LocalScreenVisible provides visibilityController.isVisible,
        LocalNativeTopBarHeight provides insetController.topInsetPt.dp,
        LocalNativeTopBarUpdater provides onUpdateTopBar,
    ) {
        GoStopTheme {
            ScreenVisibilityProvider(appComponent = appComponent) {
                RouteScreenContent(
                    route = route,
                    appComponent = appComponent,
                    onNavigate = onNavigate,
                    onBack = onGoBack,
                    onShowAd = { _, onCompleted ->
                        IosInterstitialAdLauncherRegistry.current().showAd(onCompleted)
                    },
                )
            }
        }
    }
}
