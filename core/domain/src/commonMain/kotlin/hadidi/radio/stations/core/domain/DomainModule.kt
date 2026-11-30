package hadidi.radio.stations.core.domain

import hadidi.radio.stations.core.domain.usecase.GetBrandsUseCase
import hadidi.radio.stations.core.domain.usecase.GetLatestEpisodesUseCase
import hadidi.radio.stations.core.domain.usecase.ObservePlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.ObserveResumePointsUseCase
import hadidi.radio.stations.core.domain.usecase.PlayOrPauseUseCase
import hadidi.radio.stations.core.domain.usecase.PlayerCommands
import hadidi.radio.stations.core.domain.usecase.RecordResumePointsUseCase
import hadidi.radio.stations.core.domain.usecase.SeekByUseCase
import hadidi.radio.stations.core.domain.usecase.SeekToUseCase
import hadidi.radio.stations.core.domain.usecase.StopPlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.TogglePlaybackUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule = module {
    singleOf(::PlayerCommands)
    factoryOf(::GetBrandsUseCase)
    factoryOf(::GetLatestEpisodesUseCase)
    factoryOf(::ObservePlaybackUseCase)
    factoryOf(::ObserveResumePointsUseCase)
    factoryOf(::PlayOrPauseUseCase)
    factoryOf(::RecordResumePointsUseCase)
    factoryOf(::SeekByUseCase)
    factoryOf(::SeekToUseCase)
    factoryOf(::StopPlaybackUseCase)
    factoryOf(::TogglePlaybackUseCase)
}
