plugins {
    id("radiostations.kmp")
    id("radiostations.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.designsystem)
            api(projects.core.domain)
        }
        jvmTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}
