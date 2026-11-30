import org.gradle.api.Project
import org.gradle.api.provider.Provider
import java.util.Properties

/**
 * The Radio France Open API key, read lazily from the git-ignored `local.properties` (`openapi.key=...`),
 * or else from the `OPEN_API_KEY` environment variable (CI). A blank value counts as missing, whatever its source.
 */
fun Project.openApiKey(): Provider<String> {
    val localKey = providers.fileContents(isolated.rootProject.projectDirectory.file("local.properties"))
        .asText
        .map { content -> Properties().apply { load(content.reader()) }.getProperty("openapi.key").orEmpty().trim() }
        .filter(String::isNotBlank)
    val environmentKey = providers.environmentVariable("OPEN_API_KEY").map(String::trim).filter(String::isNotBlank)
    return localKey.orElse(environmentKey)
}
