package hadidi.radio.stations.core.network

interface BrandsRemoteDataSource {

    suspend fun fetchBrands(fetchPolicy: RemoteFetchPolicy): List<RemoteBrand>
}
