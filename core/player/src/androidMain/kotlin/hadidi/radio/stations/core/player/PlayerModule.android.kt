package hadidi.radio.stations.core.player

import org.koin.core.module.Module
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual fun platformModule(): Module = module {
    singleOf(::Media3AudioPlayer) { onClose { player -> player?.release() } } bind AudioPlayer::class
}
