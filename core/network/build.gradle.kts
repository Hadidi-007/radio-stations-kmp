plugins {
    id("radiostations.graphql")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.apollo.cache)
            implementation(libs.apollo.runtime)
        }
        jvmTest.dependencies {
            implementation(libs.apollo.mockserver)
            implementation(projects.core.domain)
        }
    }
}

apollo {
    service("openapi") {
        packageName.set("hadidi.radio.stations.core.network.generated")
        // Generated types stay internal: the module exposes its own Remote* models only.
        generateAsInternal.set(true)
        introspection {
            endpointUrl.set("https://openapi.radiofrance.fr/v1/graphql")
            schemaFile.set(file("src/commonMain/graphql/schema.graphqls"))
            headers.putAll(openApiKey().map { key -> mapOf("X-Token" to key) }.orElse(emptyMap()))
        }
    }
}
