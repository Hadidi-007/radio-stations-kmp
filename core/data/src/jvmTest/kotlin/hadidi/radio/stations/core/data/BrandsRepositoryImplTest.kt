package hadidi.radio.stations.core.data

import hadidi.radio.stations.core.data.mapper.BrandMapper
import hadidi.radio.stations.core.data.mapper.StationMapper
import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.network.BrandsRemoteDataSource
import hadidi.radio.stations.core.network.RemoteBrand
import hadidi.radio.stations.core.network.RemoteFetchPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk

class BrandsRepositoryImplTest :
    FunSpec({

        val brandsRemoteDataSource = mockk<BrandsRemoteDataSource>()

        val brandsRepository = BrandsRepositoryImpl(
            brandsRemoteDataSource = brandsRemoteDataSource,
            brandMapper = BrandMapper(stationMapper = StationMapper()),
        )

        val playableBrand = RemoteBrand(
            id = "FRANCEINTER",
            title = "France Inter",
            baseline = null,
            liveStream = "https://icecast.radiofrance.fr/franceinter-midfi.mp3",
            webRadios = emptyList(),
            localRadios = emptyList(),
        )
        val unplayableBrand = playableBrand.copy(id = "EMPTY", liveStream = null)

        FetchPolicyScenario.entries.forEach { scenario ->
            test(
                "Given forceRefresh=${scenario.forceRefresh}, When getting brands, Then fetch with ${scenario.expectedPolicy}",
            ) {
                coEvery {
                    brandsRemoteDataSource.fetchBrands(
                        scenario.expectedPolicy,
                    )
                } returns listOf(playableBrand, unplayableBrand)
                val brands = brandsRepository.getBrands(forceRefresh = scenario.forceRefresh)
                brands.map { brand -> brand.id } shouldBe listOf(BrandId("FRANCEINTER"))
            }
        }
    })

private enum class FetchPolicyScenario(val forceRefresh: Boolean, val expectedPolicy: RemoteFetchPolicy) {
    CACHED(forceRefresh = false, expectedPolicy = RemoteFetchPolicy.CACHE_FIRST),
    FORCED(forceRefresh = true, expectedPolicy = RemoteFetchPolicy.NETWORK_ONLY),
}
