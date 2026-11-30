package hadidi.radio.stations.feature.player

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val playerFeatureModule = module {
    factoryOf(::PlayerUiStateMapper)
    viewModelOf(::PlayerViewModel)
}
