package hadidi.radio.stations.core.domain.repository

import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.ResumePoint
import kotlinx.coroutines.flow.Flow

interface ResumePointsRepository {

    fun observeResumePoints(): Flow<Map<EpisodeId, ResumePoint>>

    suspend fun getResumePoint(episodeId: EpisodeId): ResumePoint?

    suspend fun save(resumePoint: ResumePoint)

    suspend fun delete(episodeId: EpisodeId)
}
