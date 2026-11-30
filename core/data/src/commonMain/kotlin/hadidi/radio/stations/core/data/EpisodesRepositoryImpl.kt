package hadidi.radio.stations.core.data

import hadidi.radio.stations.core.data.mapper.EpisodeMapper
import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.repository.EpisodesRepository
import hadidi.radio.stations.core.network.EpisodesRemoteDataSource
import hadidi.radio.stations.core.network.RemoteFetchPolicy

internal class EpisodesRepositoryImpl(
    private val episodesRemoteDataSource: EpisodesRemoteDataSource,
    private val episodeMapper: EpisodeMapper,
) : EpisodesRepository {

    override suspend fun getLatestEpisodes(brandId: BrandId, forceRefresh: Boolean): List<Episode> =
        episodesRemoteDataSource
            .fetchLatestEpisodes(
                stationId = brandId.value,
                count = DIFFUSIONS_PER_REQUEST,
                fetchPolicy = if (forceRefresh) RemoteFetchPolicy.NETWORK_ONLY else RemoteFetchPolicy.CACHE_FIRST,
            )
            .mapNotNull { remoteEpisode -> episodeMapper.map(remoteEpisode, brandId) }
            .distinctBy(Episode::streamUrl)
}

/**
 * Many diffusions are not published as podcasts (news, music), so more are asked than shown. Measured on the API:
 * 30 answers in a few seconds, while 50 to 100 regularly hit its time limit and come back empty.
 */
internal const val DIFFUSIONS_PER_REQUEST = 30
