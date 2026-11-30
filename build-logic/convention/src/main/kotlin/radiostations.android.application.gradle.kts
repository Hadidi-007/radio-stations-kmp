plugins {
    id("com.android.application")
    id("io.gitlab.arturbosch.detekt")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin.jvmToolchain(BuildConstants.JVM_TARGET)

android {
    namespace = BuildConstants.NAMESPACE + ".android"
    compileSdk = BuildConstants.ANDROID_COMPILE_SDK

    defaultConfig {
        applicationId = BuildConstants.APPLICATION_ID
        minSdk = BuildConstants.ANDROID_MIN_SDK
        targetSdk = BuildConstants.ANDROID_TARGET_SDK
        versionCode = BuildConstants.VERSION_CODE
        versionName = BuildConstants.VERSION_NAME
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signed with the debug key so that a minified build can be installed locally:
            // a published app would read its signing configuration from CI secrets.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }

    lint {
        abortOnError = true
        warningsAsErrors = true
        // These checks query the internet at build time: their result changes with other people's releases,
        // not with this code. Dependency updates come from Dependabot instead.
        disable += setOf("NewerVersionAvailable", "GradleDependency", "AndroidGradlePluginVersion")
    }
}

dependencies {
    "coreLibraryDesugaring"(catalog.findLibrary("desugar-jdk").get())
    "implementation"(platform(catalog.findLibrary("koin-platform").get()))
}

configureDetekt()
