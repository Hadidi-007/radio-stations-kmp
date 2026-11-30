// A feature module: its screens, ViewModels and string resources, on top of core:ui.
plugins {
    id("radiostations.kmp.android")
    id("radiostations.compose")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
fun library(alias: String) = catalog.findLibrary(alias).get()

kotlin {
    android {
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:ui"))
            implementation(library("compose-resources"))
            implementation(library("koin-compose-viewmodel"))
            implementation(library("koin-viewmodel"))
            implementation(library("lifecycle-runtime-compose"))
            implementation(library("lifecycle-viewmodel"))
            implementation(library("lifecycle-viewmodel-savedstate"))
        }
        jvmTest.dependencies {
            implementation(project(":core:testing"))
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = moduleNamespace() + ".resources"
}
