plugins {
    id("radiostations.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.collections.immutable)
        }
    }
}
