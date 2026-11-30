package hadidi.radio.stations.core.domain.repository

import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.domain.model.Episode

interface EpisodesRepository {

    /** Most recent playable replays of a brand, newest first. */
    suspend fun getLatestEpisodes(brandId: BrandId, forceRefresh: Boolean): List<Episode>
}
