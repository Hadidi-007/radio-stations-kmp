plugins {
    kotlin("multiplatform")
    // Kotlin/Native has no reflection to find the specs: the Kotest plugin adds its KSP processor to the native
    // test compilations ("kspIosSimulatorArm64Test"…), which lists them for the test binary. The JVM keeps JUnit 5.
    id("com.google.devtools.ksp")
    id("io.kotest")
    id("io.gitlab.arturbosch.detekt")
    id("org.jetbrains.kotlinx.kover")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
fun library(alias: String) = catalog.findLibrary(alias).get()

kotlin {
    jvmToolchain(BuildConstants.JVM_TARGET)
    jvm()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(project.dependencies.platform(library("koin-platform")))
            implementation(library("koin-core"))
            implementation(library("coroutines-core"))
            implementation(library("kermit"))
        }
        // Common tests run on the JVM and on the iOS simulator (iosSimulatorArm64Test).
        commonTest.dependencies {
            implementation(library("kotest-assertions"))
            implementation(library("kotest-framework"))
            implementation(library("coroutines-test"))
            implementation(library("turbine"))
        }
        // JVM only: the JUnit Platform runner of Gradle's Test task, and MockK (no Kotlin/Native version).
        jvmTest.dependencies {
            implementation(library("kotest-runner"))
            implementation(library("mockk"))
        }
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

configureDetekt()
