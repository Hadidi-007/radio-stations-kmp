// Generates AppSecrets.OPEN_API_KEY in the module's commonMain (see README, "Démarrer").
plugins {
    id("radiostations.kmp")
}

val generateAppSecrets = tasks.register<GenerateAppSecretsTask>("generateAppSecrets") {
    apiKey.set(openApiKey())
    allowMissingKey.set(providers.gradleProperty("allowMissingApiKey").isPresent)
    packageName.set(moduleNamespace())
    outputDirectory.set(layout.buildDirectory.dir("generated/secrets/commonMain/kotlin"))
}

kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(generateAppSecrets.map { task -> task.outputDirectory })
        }
    }
}
