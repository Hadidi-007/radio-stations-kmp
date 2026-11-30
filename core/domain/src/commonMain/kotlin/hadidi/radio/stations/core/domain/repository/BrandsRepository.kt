package hadidi.radio.stations.core.domain.repository

import hadidi.radio.stations.core.domain.model.Brand

interface BrandsRepository {

    /**
     * @param forceRefresh bypasses any local cache. The Open API is limited to a daily quota,
     * so callers should only force a refresh on an explicit user action.
     */
    suspend fun getBrands(forceRefresh: Boolean): List<Brand>
}
