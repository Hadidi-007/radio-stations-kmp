plugins {
    id("radiostations.kmp")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.domain)
            implementation(projects.core.database)
            implementation(projects.core.network)
            implementation(projects.core.player)
        }
        jvmTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}
