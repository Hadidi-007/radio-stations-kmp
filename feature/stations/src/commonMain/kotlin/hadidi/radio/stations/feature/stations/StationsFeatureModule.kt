package hadidi.radio.stations.feature.stations

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val stationsFeatureModule = module {
    factoryOf(::StationsUiStateMapper)
    viewModelOf(::StationsViewModel)
}
