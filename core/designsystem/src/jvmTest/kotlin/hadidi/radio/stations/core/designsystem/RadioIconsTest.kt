package hadidi.radio.stations.core.designsystem

import hadidi.radio.stations.core.designsystem.icons.RadioIcons
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty

/** Icons are parsed from raw path strings at runtime: a typo would only crash when the icon is first drawn. */
class RadioIconsTest :
    FunSpec({

        listOf(
            RadioIcons::Live,
            RadioIcons::Replays,
            RadioIcons::SkipBack,
            RadioIcons::Play,
            RadioIcons::Pause,
            RadioIcons::Close,
            RadioIcons::ExpandMore,
            RadioIcons::ExpandLess,
            RadioIcons::SignalOff,
        ).forEach { icon ->
            test("Given the ${icon.name} path data, When the icon is built, Then it is parsed into drawing nodes") {
                icon.get().root.shouldNotBeEmpty()
            }
        }
    })
