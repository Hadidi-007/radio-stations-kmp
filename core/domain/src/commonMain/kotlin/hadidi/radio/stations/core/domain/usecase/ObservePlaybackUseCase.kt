package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class ObservePlaybackUseCase internal constructor(private val playerRepository: PlayerRepository) {

    operator fun invoke(): Flow<Playback> = playerRepository.observePlayback()
        .distinctUntilChanged()
}
