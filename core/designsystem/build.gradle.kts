plugins {
    id("radiostations.kmp.android")
    id("radiostations.compose")
}

kotlin {
    android {
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.foundation)
            api(libs.compose.material3)
            api(libs.compose.runtime)
            api(libs.compose.ui)
            api(libs.compose.ui.tooling.preview)
            implementation(libs.compose.resources)
        }
    }
}

// Internal Res class: features reach these strings through the design system functions, never the keys.
compose.resources {
    publicResClass = false
    packageOfResClass = moduleNamespace() + ".resources"
}
