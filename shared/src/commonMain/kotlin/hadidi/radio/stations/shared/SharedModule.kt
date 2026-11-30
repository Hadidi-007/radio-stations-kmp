package hadidi.radio.stations.shared

import hadidi.radio.stations.core.data.dataModule
import hadidi.radio.stations.core.domain.domainModule
import hadidi.radio.stations.core.network.OpenApiConfig
import hadidi.radio.stations.core.ui.uiModule
import hadidi.radio.stations.feature.player.playerFeatureModule
import hadidi.radio.stations.feature.replays.replaysFeatureModule
import hadidi.radio.stations.feature.stations.stationsFeatureModule
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module

/** Composition root: the only place knowing every layer, wiring configurations and dispatchers into the graph. */
internal val sharedModule = module {
    includes(dataModule, domainModule, uiModule, playerFeatureModule, replaysFeatureModule, stationsFeatureModule)

    single { ResumePointsRecorder(recordResumePointsUseCase = get(), dispatcher = Dispatchers.Default) }
    single {
        OpenApiConfig(
            endpoint = RADIO_FRANCE_OPEN_API_ENDPOINT,
            apiKey = AppSecrets.OPEN_API_KEY,
        )
    }
}

private const val RADIO_FRANCE_OPEN_API_ENDPOINT = "https://openapi.radiofrance.fr/v1/graphql"
