package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.database.ResumePointEntity
import hadidi.radio.stations.core.domain.model.ResumePoint
import kotlin.time.Instant

internal class ResumePointEntityMapper {

    fun map(resumePoint: ResumePoint, updatedAt: Instant): ResumePointEntity = ResumePointEntity(
        episodeId = resumePoint.episodeId.value,
        positionMillis = resumePoint.position.inWholeMilliseconds,
        durationMillis = resumePoint.duration.inWholeMilliseconds,
        updatedAtMillis = updatedAt.toEpochMilliseconds(),
    )
}
