plugins {
    id("radiostations.kmp.android")
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            implementation(libs.media3.exoplayer)
            implementation(libs.media3.session)
        }
    }
}
