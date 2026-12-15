package zero.friends.gostopcalculator.di

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import zero.friends.data.di.DataComponent
import zero.friends.domain.model.Player
import zero.friends.domain.usecase.CleanEmptyRoundsUseCase
import zero.friends.gostopcalculator.ui.board.main.BoardViewModel
import zero.friends.gostopcalculator.ui.board.prepare.PrepareViewModel
import zero.friends.gostopcalculator.ui.board.rule.RuleLogViewModel
import zero.friends.gostopcalculator.ui.board.result.ResultViewModel
import zero.friends.gostopcalculator.ui.board.result.RoundTraceFormatter
import zero.friends.gostopcalculator.ui.board.result.ScreenType
import zero.friends.gostopcalculator.ui.board.score.ScoreViewModel
import zero.friends.gostopcalculator.ui.board.score.end.EndViewModel
import zero.friends.gostopcalculator.ui.history.HistoryViewModel
import zero.friends.gostopcalculator.ui.precondition.PlayerViewModel
import zero.friends.gostopcalculator.ui.precondition.RuleViewModel
import zero.friends.gostopcalculator.ui.history.guide.GuideViewModel
import zero.friends.gostopcalculator.util.ScreenCaptureManager
import zero.friends.gostopcalculator.util.review.InAppReviewCoordinator
import zero.friends.gostopcalculator.util.review.InAppReviewLauncherRegistry
import zero.friends.gostopcalculator.util.update.ForceUpdateCoordinator
import zero.friends.gostopcalculator.util.update.ForceUpdateGatewayRegistry

@Component
abstract class AppComponent(
    @Component val dataComponent: DataComponent
) {
    abstract val historyViewModel: HistoryViewModel
    abstract val playerViewModel: PlayerViewModel
    abstract val guideViewModel: GuideViewModel
    val screenCaptureManager: ScreenCaptureManager by lazy {
        ScreenCaptureManager()
    }
    val inAppReviewCoordinator: InAppReviewCoordinator by lazy {
        InAppReviewCoordinator(
            appPreference = dataComponent.appPreference,
            launcher = InAppReviewLauncherRegistry.delegatingLauncher(),
        )
    }
    val forceUpdateCoordinator: ForceUpdateCoordinator by lazy {
        ForceUpdateCoordinator(
            appPreference = dataComponent.appPreference,
            gateway = ForceUpdateGatewayRegistry.delegatingGateway(),
        )
    }
    abstract val roundTraceFormatter: RoundTraceFormatter
    abstract val cleanEmptyRoundsUseCase: CleanEmptyRoundsUseCase

    @Provides
    fun provideScreenCaptureManager(): ScreenCaptureManager = screenCaptureManager

    @Provides
    fun provideInAppReviewCoordinator(): InAppReviewCoordinator = inAppReviewCoordinator

    @Provides
    fun provideForceUpdateCoordinator(): ForceUpdateCoordinator = forceUpdateCoordinator

    abstract val ruleViewModelFactory: (players: List<Player>, gameName: String) -> RuleViewModel
    abstract val boardViewModelFactory: (gameId: Long) -> BoardViewModel
    abstract val prepareViewModelFactory: (gameId: Long) -> PrepareViewModel
    abstract val ruleLogViewModelFactory: (gameId: Long) -> RuleLogViewModel
    abstract val scoreViewModelFactory: (gameId: Long, roundId: Long) -> ScoreViewModel
    abstract val endViewModelFactory: (gameId: Long, roundId: Long) -> EndViewModel
    abstract val resultViewModelFactory: (gameId: Long, roundId: Long, initialScreenType: ScreenType?) -> ResultViewModel
}



expect fun createAppComponent(): AppComponent
