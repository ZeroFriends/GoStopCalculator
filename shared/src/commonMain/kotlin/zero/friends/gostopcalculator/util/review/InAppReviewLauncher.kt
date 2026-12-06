package zero.friends.gostopcalculator.util.review

import kotlin.concurrent.Volatile

interface InAppReviewRequestToken {
    fun isCancelled(): Boolean
}

interface InAppReviewLauncher {
    fun isOnline(): Boolean
    fun canRequestReviewNow(): Boolean
    fun launchReview(
        token: InAppReviewRequestToken,
        onComplete: (launched: Boolean) -> Unit,
    )
    fun logDebug(message: String)
}

object NoOpInAppReviewLauncher : InAppReviewLauncher {
    override fun isOnline(): Boolean = false
    override fun canRequestReviewNow(): Boolean = false
    override fun launchReview(
        token: InAppReviewRequestToken,
        onComplete: (launched: Boolean) -> Unit,
    ) {
        onComplete(false)
    }

    override fun logDebug(message: String) = Unit
}

object InAppReviewLauncherRegistry {
    @Volatile
    private var delegate: InAppReviewLauncher = NoOpInAppReviewLauncher

    fun install(launcher: InAppReviewLauncher) {
        delegate = launcher
    }

    fun reset() {
        delegate = NoOpInAppReviewLauncher
    }

    fun current(): InAppReviewLauncher = delegate

    fun delegatingLauncher(): InAppReviewLauncher = object : InAppReviewLauncher {
        override fun isOnline(): Boolean = current().isOnline()
        override fun canRequestReviewNow(): Boolean = current().canRequestReviewNow()
        override fun launchReview(
            token: InAppReviewRequestToken,
            onComplete: (launched: Boolean) -> Unit,
        ) = current().launchReview(token, onComplete)

        override fun logDebug(message: String) = current().logDebug(message)
    }
}
