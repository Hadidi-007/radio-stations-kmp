package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.database.ResumePointEntity
import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.ResumePoint
import hadidi.radio.stations.core.domain.model.buildResumePoint
import kotlin.time.Duration.Companion.milliseconds

internal class ResumePointMapper {

    /** Goes through the domain rules again: a row that no longer makes sense is simply not resumed. */
    fun map(entity: ResumePointEntity): ResumePoint? = buildResumePoint(
        episodeId = EpisodeId(entity.episodeId),
        position = entity.positionMillis.milliseconds,
        duration = entity.durationMillis.milliseconds,
    )
}
