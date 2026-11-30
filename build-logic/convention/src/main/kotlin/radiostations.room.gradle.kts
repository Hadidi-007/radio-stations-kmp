import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import androidx.room.gradle.RoomExtension

plugins {
    id("radiostations.kmp.android")
    id("com.google.devtools.ksp")
    id("androidx.room")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
fun library(alias: String) = catalog.findLibrary(alias).get()

// Exported schemas are versioned: they document every version of the database and are needed to test migrations.
extensions.configure<RoomExtension> {
    schemaDirectory("$projectDir/schemas")
}

kotlin {
    compilerOptions {
        // Room's database constructor is an `expect object` whose `actual` is generated for each platform.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        commonMain.dependencies {
            implementation(library("room-runtime"))
            implementation(library("sqlite-bundled"))
        }
    }
}

// One KSP configuration per target ("kspJvm", "kspIosArm64"…): the targets are declared once, in radiostations.kmp.
kotlin.targets.configureEach {
    if (platformType != KotlinPlatformType.common) {
        dependencies.add("ksp" + targetName.replaceFirstChar(Char::uppercase), library("room-compiler"))
    }
}
