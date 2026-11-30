package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.ResumePoint
import hadidi.radio.stations.core.domain.repository.ResumePointsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

/** The resume points are a bonus: if the local database fails, the replays are listed without progress. */
class ObserveResumePointsUseCase internal constructor(private val resumePointsRepository: ResumePointsRepository) {

    operator fun invoke(): Flow<Map<EpisodeId, ResumePoint>> = resumePointsRepository.observeResumePoints()
        .catch { emit(emptyMap()) }
}
