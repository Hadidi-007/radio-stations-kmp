package hadidi.radio.stations.core.testing

import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.repository.EpisodesRepository

/** Returns the episodes of each brand (none for an unknown brand) and records the requests it receives. */
class FakeEpisodesRepository(var episodesByBrand: Map<BrandId, List<Episode>> = emptyMap()) : EpisodesRepository {

    /** When set, every request throws it, like an unreachable API (or a cancelled caller). */
    var failure: Throwable? = null

    private val receivedRequests = mutableListOf<Request>()

    /** The requests received, oldest first. */
    val requests: List<Request> get() = receivedRequests.toList()

    override suspend fun getLatestEpisodes(brandId: BrandId, forceRefresh: Boolean): List<Episode> {
        receivedRequests += Request(brandId, forceRefresh)
        failure?.let { throw it }
        return episodesByBrand[brandId].orEmpty()
    }

    data class Request(val brandId: BrandId, val forceRefresh: Boolean)
}
