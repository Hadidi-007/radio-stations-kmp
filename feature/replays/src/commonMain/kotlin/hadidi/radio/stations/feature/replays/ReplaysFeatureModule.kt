package hadidi.radio.stations.feature.replays

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val replaysFeatureModule = module {
    factoryOf(::ReplaysUiStateMapper)
    viewModelOf(::ReplaysViewModel)
}
