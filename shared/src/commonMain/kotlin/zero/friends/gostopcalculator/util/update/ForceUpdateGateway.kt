package zero.friends.gostopcalculator.util.update

import kotlin.concurrent.Volatile

data class ForceUpdateConfig(
    val minRequiredBuild: Long,
    val storeUrl: String,
)

interface ForceUpdateGateway {
    fun currentBuildNumber(): Long
    fun isDisabledForTesting(): Boolean
    fun getActivatedConfig(): ForceUpdateConfig?
    fun fetchConfig(
        forceRefresh: Boolean = false,
        onComplete: (ForceUpdateConfig?) -> Unit,
    )
    fun openStore(storeUrl: String): Boolean
    fun logDebug(message: String)
}

object NoOpForceUpdateGateway : ForceUpdateGateway {
    override fun currentBuildNumber(): Long = Long.MAX_VALUE
    override fun isDisabledForTesting(): Boolean = false
    override fun getActivatedConfig(): ForceUpdateConfig? = null
    override fun fetchConfig(
        forceRefresh: Boolean,
        onComplete: (ForceUpdateConfig?) -> Unit,
    ) {
        onComplete(null)
    }

    override fun openStore(storeUrl: String): Boolean = false
    override fun logDebug(message: String) = Unit
}

object ForceUpdateGatewayRegistry {
    @Volatile
    private var delegate: ForceUpdateGateway = NoOpForceUpdateGateway

    fun install(gateway: ForceUpdateGateway) {
        delegate = gateway
    }

    fun reset() {
        delegate = NoOpForceUpdateGateway
    }

    fun current(): ForceUpdateGateway = delegate

    fun delegatingGateway(): ForceUpdateGateway = object : ForceUpdateGateway {
        override fun currentBuildNumber(): Long = current().currentBuildNumber()
        override fun isDisabledForTesting(): Boolean = current().isDisabledForTesting()
        override fun getActivatedConfig(): ForceUpdateConfig? = current().getActivatedConfig()
        override fun fetchConfig(
            forceRefresh: Boolean,
            onComplete: (ForceUpdateConfig?) -> Unit,
        ) = current().fetchConfig(forceRefresh, onComplete)
        override fun openStore(storeUrl: String): Boolean = current().openStore(storeUrl)
        override fun logDebug(message: String) = current().logDebug(message)
    }
}
