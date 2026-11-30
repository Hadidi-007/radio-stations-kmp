package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.buildEpisode
import hadidi.radio.stations.core.network.RemoteEpisode

internal class EpisodeMapper {

    fun map(remote: RemoteEpisode, brandId: BrandId): Episode? = buildEpisode(
        id = remote.id,
        brandId = brandId.value,
        title = remote.title,
        showTitle = remote.showTitle,
        audioUrl = remote.audioUrl,
        durationSeconds = remote.durationSeconds,
    )
}
