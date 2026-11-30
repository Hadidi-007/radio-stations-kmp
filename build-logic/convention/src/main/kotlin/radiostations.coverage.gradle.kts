// Applied to the root project: one coverage report over the unit tests of every module.
//   ./gradlew koverHtmlReport   (build/reports/kover/html/index.html)
//   ./gradlew koverVerify       (fails under the minimum below)
plugins {
    id("org.jetbrains.kotlinx.kover")
}

val coveredModules = listOf(
    ":core:data", ":core:database", ":core:designsystem", ":core:domain", ":core:network", ":core:player", ":core:ui",
    ":feature:player", ":feature:replays", ":feature:stations", ":shared",
)

dependencies {
    coveredModules.forEach { module -> add("kover", project(module)) }
}

kover {
    reports {
        filters {
            excludes {
                // Generated code (Apollo, Room, Compose resources) and the secret constant.
                packages("hadidi.radio.stations.core.network.generated")
                classes("*_Impl", "*_Impl\$*", "*.resources.*", "*.AppSecrets", "*ComposableSingletons*")
                // Compose UI is not unit tested (see README): its screens and the design system stay out of the ratio.
                annotatedBy("androidx.compose.runtime.Composable", "androidx.compose.ui.tooling.preview.Preview")
                packages("hadidi.radio.stations.core.designsystem")
                // The native players drive Media3 and AVFoundation: they are checked on devices, not by unit tests.
                classes("*.Media3AudioPlayer*", "*.AudioPlaybackService*", "*.LiveEdgePlayer*")
                packages("hadidi.radio.stations.feature.stations.ui", "hadidi.radio.stations.feature.replays.ui", "hadidi.radio.stations.feature.player.ui")
            }
        }
        verify {
            rule {
                minBound(90)
            }
        }
    }
}
