package hadidi.radio.stations.shared

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

/** Called once by each platform when the application starts. Swift calls `initKoinIos`, which keeps Koin out of the iOS API. */
@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
fun initKoin(platformDeclaration: KoinAppDeclaration = {}) {
    val koin = startKoin {
        platformDeclaration()
        modules(sharedModule)
    }.koin
    koin.get<ResumePointsRecorder>().start()
}
