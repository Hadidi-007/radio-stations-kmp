// Stability reports: ./gradlew <task> -PcomposeReports
plugins {
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

composeCompiler {
    if (providers.gradleProperty("composeReports").isPresent) {
        reportsDestination = layout.buildDirectory.dir("compose/reports")
        metricsDestination = layout.buildDirectory.dir("compose/metrics")
    }
}
