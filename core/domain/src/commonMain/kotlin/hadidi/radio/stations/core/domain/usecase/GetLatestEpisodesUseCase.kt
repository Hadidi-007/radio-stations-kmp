package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.repository.EpisodesRepository

class GetLatestEpisodesUseCase internal constructor(private val episodesRepository: EpisodesRepository) {

    suspend operator fun invoke(brandId: BrandId, forceRefresh: Boolean): Result<List<Episode>> = runSuspendCatching {
        episodesRepository.getLatestEpisodes(brandId, forceRefresh)
    }
}
