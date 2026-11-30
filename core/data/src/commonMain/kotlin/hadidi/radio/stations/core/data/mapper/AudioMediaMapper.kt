package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.domain.model.Station
import hadidi.radio.stations.core.player.AudioMedia

internal class AudioMediaMapper {

    fun map(playable: Playable): AudioMedia = when (playable) {
        is Station -> AudioMedia(
            id = playable.id.value,
            title = playable.title,
            subtitle = playable.description,
            url = playable.streamUrl,
            isLive = true,
        )

        is Episode -> AudioMedia(
            id = playable.id.value,
            title = playable.title,
            subtitle = playable.showTitle,
            url = playable.streamUrl,
            isLive = false,
        )
    }
}
