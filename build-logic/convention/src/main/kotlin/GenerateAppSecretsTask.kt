import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

/** Turns the Open API key into a Kotlin constant, so that it never lands in the sources. */
@CacheableTask
abstract class GenerateAppSecretsTask : DefaultTask() {

    @get:Input
    @get:Optional
    abstract val apiKey: Property<String>

    /** Lets the checks that never call the API (detekt, unit tests) run without a key, e.g. on a fork's pull request. */
    @get:Input
    abstract val allowMissingKey: Property<Boolean>

    @get:Input
    abstract val packageName: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val key = apiKey.orNull ?: if (allowMissingKey.get()) {
            logger.warn("w: Missing Open API key: the generated app cannot reach the API.")
            ""
        } else {
            throw GradleException(
                "Missing Open API key: add openapi.key to local.properties or set OPEN_API_KEY (see README). " +
                    "Checks that never call the API can run with -PallowMissingApiKey.",
            )
        }
        val packagePath = packageName.get().replace('.', '/')
        val file = outputDirectory.file("$packagePath/AppSecrets.kt").get().asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package ${packageName.get()}
            |
            |internal object AppSecrets {
            |    const val OPEN_API_KEY: String = "${key.escapedForKotlinString()}"
            |}
            |
            """.trimMargin(),
        )
    }
}

private fun String.escapedForKotlinString(): String = replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$")
