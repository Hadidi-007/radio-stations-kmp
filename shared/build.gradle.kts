import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("radiostations.kmp.android")
    id("radiostations.compose")
    id("radiostations.secrets")
}

kotlin {
    android {
        androidResources {
            enable = true
        }
    }

    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.core.data)
                implementation(projects.core.designsystem)
                implementation(projects.core.domain)
                implementation(projects.core.network)
                implementation(projects.core.ui)
                implementation(projects.feature.player)
                implementation(projects.feature.replays)
                implementation(projects.feature.stations)
                implementation(libs.compose.resources)
                implementation(libs.compose.ui.backhandler)
            }
        }
        jvmTest.dependencies {
            implementation(libs.lifecycle.viewmodel.savedstate)
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = moduleNamespace() + ".resources"
}
