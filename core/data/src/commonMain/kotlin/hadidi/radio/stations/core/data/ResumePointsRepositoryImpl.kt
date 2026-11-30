package hadidi.radio.stations.core.data

import co.touchlab.kermit.Logger
import hadidi.radio.stations.core.data.mapper.ResumePointEntityMapper
import hadidi.radio.stations.core.data.mapper.ResumePointMapper
import hadidi.radio.stations.core.database.ResumePointDao
import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.ResumePoint
import hadidi.radio.stations.core.domain.repository.ResumePointsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

internal class ResumePointsRepositoryImpl(
    private val resumePointDao: ResumePointDao,
    private val clock: Clock,
    private val resumePointMapper: ResumePointMapper,
    private val resumePointEntityMapper: ResumePointEntityMapper,
) : ResumePointsRepository {

    override fun observeResumePoints(): Flow<Map<EpisodeId, ResumePoint>> = resumePointDao.observeAll()
        .map { entities -> entities.mapNotNull(resumePointMapper::map).associateBy(ResumePoint::episodeId) }
        .catch { error ->
            logger.w(error) { "Resume points could not be read" }
            throw error
        }

    override suspend fun getResumePoint(episodeId: EpisodeId): ResumePoint? = logFailure("read") {
        resumePointDao.find(episodeId.value)?.let(resumePointMapper::map)
    }

    override suspend fun save(resumePoint: ResumePoint) = logFailure("save") {
        resumePointDao.upsert(resumePointEntityMapper.map(resumePoint, updatedAt = clock.now()))
        resumePointDao.keepMostRecent(count = MAX_RESUME_POINTS)
    }

    override suspend fun delete(episodeId: EpisodeId) = logFailure("delete") {
        resumePointDao.delete(episodeId.value)
    }

    /** The domain falls back silently (a replay then starts from the beginning): the cause is logged here. */
    private suspend fun <T> logFailure(operation: String, block: suspend () -> T): T = try {
        block()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (@Suppress("TooGenericExceptionCaught") error: Exception) { // Logged, then rethrown to the domain.
        logger.w(error) { "Resume point $operation failed" }
        throw error
    }
}

/** Replays expire after a few weeks: older resume points are useless. */
internal const val MAX_RESUME_POINTS = 200

private val logger = Logger.withTag("ResumePointsRepository")
