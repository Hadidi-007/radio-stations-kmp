package hadidi.radio.stations.core.testing

import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.repository.BrandsRepository

/** Returns [brands] and records the `forceRefresh` of each request. */
class FakeBrandsRepository(var brands: List<Brand> = emptyList()) : BrandsRepository {

    /** When set, every request throws it, like an unreachable API (or a cancelled caller). */
    var failure: Throwable? = null

    private val receivedRequests = mutableListOf<Boolean>()

    /** The `forceRefresh` of each request, oldest first. */
    val requests: List<Boolean> get() = receivedRequests.toList()

    override suspend fun getBrands(forceRefresh: Boolean): List<Brand> {
        receivedRequests += forceRefresh
        failure?.let { throw it }
        return brands
    }
}
