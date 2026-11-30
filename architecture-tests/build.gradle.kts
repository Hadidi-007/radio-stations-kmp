plugins {
    id("radiostations.kmp")
}

kotlin {
    sourceSets {
        jvmTest.dependencies {
            implementation(libs.konsist)
        }
    }
}

tasks.withType<Test>().configureEach {
    // Konsist parses every Kotlin file of the build (modules and build-logic): any change must re-run these checks.
    val sources = fileTree(isolated.rootProject.projectDirectory) {
        include("**/src/**/*.kt")
        exclude("**/build/**", ".gradle/**", "**/.kotlin/**")
    }
    inputs.files(sources).withPathSensitivity(PathSensitivity.RELATIVE).withPropertyName("buildSources")
}
