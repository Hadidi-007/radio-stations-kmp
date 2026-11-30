package hadidi.radio.stations.core.network

import hadidi.radio.stations.core.domain.model.KnownBrand
import hadidi.radio.stations.core.network.generated.type.StationsEnum
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldNotBe

/** The brand identifiers written in the domain must exist in the Open API schema: a typo would only show as a grey tile. */
class KnownBrandTest :
    FunSpec({

        KnownBrand.entries.forEach { brand ->
            test(
                "Given $brand, When looking it up in the schema, Then ${brand.id.value} is a station of the Open API",
            ) {
                StationsEnum.safeValueOf(brand.id.value) shouldNotBe StationsEnum.UNKNOWN__
            }
        }
    })
