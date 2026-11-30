package hadidi.radio.stations.core.data

import hadidi.radio.stations.core.data.mapper.AudioMediaMapper
import hadidi.radio.stations.core.data.mapper.BrandMapper
import hadidi.radio.stations.core.data.mapper.EpisodeMapper
import hadidi.radio.stations.core.data.mapper.PlaybackProgressMapper
import hadidi.radio.stations.core.data.mapper.PlaybackStatusMapper
import hadidi.radio.stations.core.data.mapper.ResumePointEntityMapper
import hadidi.radio.stations.core.data.mapper.ResumePointMapper
import hadidi.radio.stations.core.data.mapper.StationMapper
import hadidi.radio.stations.core.database.databaseModule
import hadidi.radio.stations.core.domain.repository.BrandsRepository
import hadidi.radio.stations.core.domain.repository.EpisodesRepository
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import hadidi.radio.stations.core.domain.repository.ResumePointsRepository
import hadidi.radio.stations.core.network.networkModule
import hadidi.radio.stations.core.player.playerModule
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.time.Clock

val dataModule = module {
    includes(databaseModule, networkModule, playerModule)

    single<Clock> { Clock.System }
    factoryOf(::BrandsRepositoryImpl) bind BrandsRepository::class
    factoryOf(::EpisodesRepositoryImpl) bind EpisodesRepository::class
    singleOf(::PlayerRepositoryImpl) bind PlayerRepository::class
    factoryOf(::ResumePointsRepositoryImpl) bind ResumePointsRepository::class

    factoryOf(::AudioMediaMapper)
    factoryOf(::BrandMapper)
    factoryOf(::EpisodeMapper)
    factoryOf(::PlaybackProgressMapper)
    factoryOf(::PlaybackStatusMapper)
    factoryOf(::ResumePointEntityMapper)
    factoryOf(::ResumePointMapper)
    factoryOf(::StationMapper)
}
