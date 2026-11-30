package hadidi.radio.stations.core.testing

import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration

/**
 * A player that only records the commands it receives: they never change [playback], a test sets the state it needs.
 * Every command is recorded, even when [failure] makes it throw.
 */
class FakePlayerRepository(initialPlayback: Playback = Playback.Idle) : PlayerRepository {

    /** What the player currently reports. */
    val playback = MutableStateFlow(initialPlayback)

    /** When set, every command throws it, like a player that cannot be reached. */
    var failure: Throwable? = null

    private val received = mutableListOf<Command>()

    /** The commands received, oldest first. */
    val commands: List<Command> get() = received.toList()

    private var observed: Flow<Playback> = playback

    /**
     * From now on, [observePlayback] emits [playbacks] one by one, duplicates included, then completes
     * (a [MutableStateFlow] would merge equal states and never end): for the code that follows the player until it stops.
     * [playback] is no longer observed afterwards.
     */
    fun setPlaybackSequence(vararg playbacks: Playback) {
        observed = flowOf(*playbacks)
    }

    override fun observePlayback(): Flow<Playback> = observed

    override fun play(playable: Playable, startAt: Duration) = receive(Command.Play(playable, startAt))

    override fun pause() = receive(Command.Pause)

    override fun resume() = receive(Command.Resume)

    override fun seekTo(position: Duration) = receive(Command.SeekTo(position))

    override fun stop() = receive(Command.Stop)

    private fun receive(command: Command) {
        received += command
        failure?.let { throw it }
    }

    sealed interface Command {
        data class Play(val playable: Playable, val startAt: Duration) : Command

        data object Pause : Command

        data object Resume : Command

        data class SeekTo(val position: Duration) : Command

        data object Stop : Command
    }
}
