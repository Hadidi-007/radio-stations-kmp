package hadidi.radio.stations.core.network.mapper

import hadidi.radio.stations.core.network.RemoteEpisode
import hadidi.radio.stations.core.network.generated.LatestEpisodesQuery

internal class RemoteEpisodeMapper {

    fun map(node: LatestEpisodesQuery.Node): RemoteEpisode = RemoteEpisode(
        id = node.id,
        title = node.title,
        showTitle = node.show?.title,
        audioUrl = node.podcastEpisode?.url,
        durationSeconds = node.podcastEpisode?.duration,
    )
}
