package zero.friends.gostopcalculator.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch

public fun <T, R> Flow<T>.mapAsync(transform: suspend (T) -> R): Flow<R> = channelFlow {
    collect { value ->
        launch { send(transform(value)) }
    }
}
