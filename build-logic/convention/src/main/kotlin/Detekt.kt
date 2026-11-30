import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Static analysis: detekt defaults, the overrides of config/detekt/detekt.yml and the ktlint rule set, on every
 * source set of the module. Formatting fixes are opt-in: `./gradlew detekt -Pdetekt.fix`.
 *
 * Only the plain `detekt` task is used. Its type resolution tasks (detektJvmMain…) run the Kotlin 2.0 compiler
 * detekt 1.23 is built with, which cannot read the metadata of libraries built with a newer Kotlin: it reports
 * false positives (unreachable code, unused functions). The two rules this project relied on are checked by
 * Konsist instead (architecture-tests): no hard-coded dispatcher, and no suspend function swallowing cancellation.
 */
internal fun Project.configureDetekt() {
    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        autoCorrect = providers.gradleProperty("detekt.fix").isPresent
    }
    // A multiplatform module has no src/main/kotlin, the only folder the plain task reads by default.
    pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
        val kotlin = extensions.getByType<KotlinMultiplatformExtension>()
        extensions.configure<DetektExtension> {
            source.setFrom(provider { kotlin.sourceSets.map { sourceSet -> sourceSet.kotlin.sourceDirectories } })
        }
    }
    // Apollo and Compose resources generate sources under build/: they are not ours to lint.
    val buildDirectory = layout.buildDirectory
    tasks.withType<Detekt>().configureEach {
        exclude { element -> element.file.startsWith(buildDirectory.get().asFile) }
    }
    val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
    dependencies {
        "detektPlugins"(catalog.findLibrary("detekt-formatting").get())
    }
}
