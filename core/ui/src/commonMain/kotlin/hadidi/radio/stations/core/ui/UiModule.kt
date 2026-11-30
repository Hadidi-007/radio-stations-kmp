package hadidi.radio.stations.core.ui

import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val uiModule = module {
    factoryOf(::ArtworkMapper)
    factoryOf(::PlaybackVisualMapper)
}
