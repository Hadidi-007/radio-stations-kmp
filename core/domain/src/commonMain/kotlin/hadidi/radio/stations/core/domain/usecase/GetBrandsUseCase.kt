package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.repository.BrandsRepository

class GetBrandsUseCase internal constructor(private val brandsRepository: BrandsRepository) {

    suspend operator fun invoke(forceRefresh: Boolean): Result<List<Brand>> = runSuspendCatching {
        brandsRepository.getBrands(forceRefresh)
    }
}
