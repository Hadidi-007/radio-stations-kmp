package hadidi.radio.stations.feature.replays

import hadidi.radio.stations.core.domain.model.Episode

internal sealed interface EpisodesCatalog {

    data object Loading : EpisodesCatalog

    data object Failed : EpisodesCatalog

    data class Loaded(val episodes: List<Episode>, val isRefreshing: Boolean) : EpisodesCatalog
}

internal fun EpisodesCatalog.loadedOrNull(): EpisodesCatalog.Loaded? = this as? EpisodesCatalog.Loaded

internal fun EpisodesCatalog.Loaded.findEpisode(episodeId: String): Episode? =
    episodes.firstOrNull { episode -> episode.id.value == episodeId }
