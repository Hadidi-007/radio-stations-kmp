plugins {
    id("radiostations.android.application")
    id("radiostations.compose")
}

dependencies {
    implementation(projects.shared)
    implementation(libs.activity.compose)
    implementation(libs.koin.android)
    debugImplementation(libs.compose.ui.tooling)
}
