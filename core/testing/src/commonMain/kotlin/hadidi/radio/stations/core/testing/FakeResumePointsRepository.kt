package hadidi.radio.stations.core.testing

import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.ResumePoint
import hadidi.radio.stations.core.domain.repository.ResumePointsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/** An in-memory database of resume points, which records the reads and writes it receives and can be told to fail. */
class FakeResumePointsRepository(vararg resumePoints: ResumePoint) : ResumePointsRepository {

    private val stored = MutableStateFlow(resumePoints.associateBy(ResumePoint::episodeId))

    /** When set, every call throws it (the observation fails when collected), like a database that cannot be opened. */
    var failure: Throwable? = null

    private var nextSaveFailure: Throwable? = null

    private val pendingReads = mutableMapOf<EpisodeId, CompletableDeferred<Unit>>()

    private val receivedReads = mutableListOf<EpisodeId>()

    private val receivedWrites = mutableListOf<Write>()

    /** The episodes whose resume point was asked for, oldest first. */
    val reads: List<EpisodeId> get() = receivedReads.toList()

    /** The saves and deletions received, oldest first, including the ones that failed. */
    val writes: List<Write> get() = receivedWrites.toList()

    /** The next [save] throws [failure], then the following ones work again: a write that fails once (disk full). */
    fun failNextSave(failure: Throwable) {
        nextSaveFailure = failure
    }

    /**
     * Makes the reads of [episodeId] wait until the returned signal is completed, like a slow database:
     * lets a test check what happens while a command waits on it.
     */
    fun holdReadsOf(episodeId: EpisodeId): CompletableDeferred<Unit> =
        CompletableDeferred<Unit>().also { signal -> pendingReads[episodeId] = signal }

    override fun observeResumePoints(): Flow<Map<EpisodeId, ResumePoint>> = flow {
        failure?.let { throw it }
        emitAll(stored)
    }

    override suspend fun getResumePoint(episodeId: EpisodeId): ResumePoint? {
        receivedReads += episodeId
        pendingReads[episodeId]?.await()
        failure?.let { throw it }
        return stored.value[episodeId]
    }

    override suspend fun save(resumePoint: ResumePoint) {
        receivedWrites += Write.Save(resumePoint)
        val saveFailure = nextSaveFailure ?: failure
        nextSaveFailure = null
        saveFailure?.let { throw it }
        stored.value += resumePoint.episodeId to resumePoint
    }

    override suspend fun delete(episodeId: EpisodeId) {
        receivedWrites += Write.Delete(episodeId)
        failure?.let { throw it }
        stored.value -= episodeId
    }

    sealed interface Write {
        data class Save(val resumePoint: ResumePoint) : Write

        data class Delete(val episodeId: EpisodeId) : Write
    }
}
