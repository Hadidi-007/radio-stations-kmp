package hadidi.radio.stations.core.domain.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * A player command reads the playback state, may wait on the database, then acts. Commands run one at a time,
 * in the order of the taps (the mutex is fair), so that a slow command never lands after a later tap.
 */
internal class PlayerCommands {

    private val mutex = Mutex()

    suspend fun <T> serialized(command: suspend () -> T): T = mutex.withLock { command() }
}
