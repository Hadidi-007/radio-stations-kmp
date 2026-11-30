package hadidi.radio.stations.core.domain.usecase

import kotlin.coroutines.cancellation.CancellationException

/**
 * Same contract as [runCatching] (a use case never throws) except that coroutine cancellation
 * is propagated: swallowing it would turn a cancelled screen into a fake functional error.
 */
internal inline fun <T> runSuspendCatching(block: () -> T): Result<T> = runCatching(block).onFailure { throwable ->
    if (throwable is CancellationException) throw throwable
}
