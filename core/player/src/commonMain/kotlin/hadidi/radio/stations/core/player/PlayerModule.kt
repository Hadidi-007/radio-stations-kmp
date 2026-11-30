package hadidi.radio.stations.core.player

import org.koin.core.module.Module
import org.koin.dsl.module

val playerModule = module {
    includes(platformModule())
}

internal expect fun platformModule(): Module
