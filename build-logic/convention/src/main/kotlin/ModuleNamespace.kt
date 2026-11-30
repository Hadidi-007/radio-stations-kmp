import org.gradle.api.Project

/** `:feature:stations` → `hadidi.radio.stations.feature.stations`: Android namespaces and resource packages follow the module path. */
fun Project.moduleNamespace(): String = BuildConstants.NAMESPACE + "." + path.removePrefix(":").replace(':', '.').replace('-', '.')
