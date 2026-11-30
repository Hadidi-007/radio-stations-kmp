package hadidi.radio.stations.core.data

import hadidi.radio.stations.core.data.mapper.BrandMapper
import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.repository.BrandsRepository
import hadidi.radio.stations.core.network.BrandsRemoteDataSource
import hadidi.radio.stations.core.network.RemoteFetchPolicy

internal class BrandsRepositoryImpl(
    private val brandsRemoteDataSource: BrandsRemoteDataSource,
    private val brandMapper: BrandMapper,
) : BrandsRepository {

    override suspend fun getBrands(forceRefresh: Boolean): List<Brand> {
        val fetchPolicy = if (forceRefresh) RemoteFetchPolicy.NETWORK_ONLY else RemoteFetchPolicy.CACHE_FIRST
        return brandsRemoteDataSource.fetchBrands(fetchPolicy).mapNotNull(brandMapper::map)
    }
}
