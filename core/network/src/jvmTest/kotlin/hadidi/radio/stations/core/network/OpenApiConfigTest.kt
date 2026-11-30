package hadidi.radio.stations.core.network

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.string.shouldNotContain

class OpenApiConfigTest :
    FunSpec({

        test("Given a configuration, When printing it, Then the API key is masked") {
            OpenApiConfig(
                endpoint = "https://openapi.radiofrance.fr/v1/graphql",
                apiKey = "secret-key",
            ).toString() shouldNotContain
                "secret-key"
        }
    })
