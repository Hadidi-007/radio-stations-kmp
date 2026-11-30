plugins {
    id("radiostations.kmp")
    id("com.android.kotlin.multiplatform.library")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin {
    android {
        compileSdk = BuildConstants.ANDROID_COMPILE_SDK
        minSdk = BuildConstants.ANDROID_MIN_SDK
        namespace = moduleNamespace()
    }

    sourceSets {
        androidMain.dependencies {
            implementation(catalog.findLibrary("coroutines-android").get())
        }
    }
}
