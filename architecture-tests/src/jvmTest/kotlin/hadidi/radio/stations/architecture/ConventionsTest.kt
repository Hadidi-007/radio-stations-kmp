package hadidi.radio.stations.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import io.kotest.core.spec.style.FunSpec

class ConventionsTest :
    FunSpec({

        val production = Konsist.scopeFromProduction()

        test("Use cases are created by the domain DI module only and expose a single invoke") {
            production.classes()
                .withNameEndingWith("UseCase")
                .assertTrue { useCase ->
                    useCase.resideInPackage("hadidi.radio.stations.core.domain.usecase..") &&
                        useCase.primaryConstructor?.hasInternalModifier == true &&
                        useCase.functions().filter { function ->
                            function.hasPublicOrDefaultModifier
                        }.map { it.name } ==
                        listOf(
                            "invoke",
                        )
                }
        }

        test(
            "Use cases report failures through their result: a command returns a Result, an observation a Flow that never fails",
        ) {
            production.classes()
                .withNameEndingWith("UseCase")
                // A collector that follows the player for the whole session: it never returns, and absorbs its write errors.
                .filterNot { useCase -> useCase.name == "RecordResumePointsUseCase" }
                .assertTrue { useCase ->
                    val returnType = useCase.functions().single { function ->
                        function.name == "invoke"
                    }.returnType?.name
                    returnType != null && (returnType.startsWith("Result<") || returnType.startsWith("Flow<"))
                }
        }

        test("Repository contracts are domain interfaces, their implementations stay internal to core:data") {
            production.interfaces()
                .withNameEndingWith("Repository")
                .assertTrue { contract -> contract.resideInPackage("hadidi.radio.stations.core.domain.repository..") }
            production.classes()
                .withNameEndingWith("RepositoryImpl")
                .assertTrue { implementation ->
                    implementation.hasInternalModifier && implementation.resideInPackage(
                        "hadidi.radio.stations.core.data..",
                    )
                }
        }

        test("ViewModels are internal to their feature") {
            production.classes()
                .withNameEndingWith("ViewModel")
                .assertTrue { viewModel ->
                    viewModel.hasInternalModifier && viewModel.resideInPackage(
                        "hadidi.radio.stations.feature..",
                    )
                }
        }

        test("Screen states are built by an internal mapper class of the feature, injected into its ViewModel") {
            production.classes()
                .withNameEndingWith("UiStateMapper")
                .assertTrue { mapper ->
                    mapper.hasInternalModifier && mapper.resideInPackage("hadidi.radio.stations.feature..")
                }
            production.classes()
                .withNameEndingWith("ViewModel")
                .assertTrue { viewModel ->
                    viewModel.primaryConstructor?.parameters?.any { parameter ->
                        parameter.type.name.endsWith("UiStateMapper")
                    } == true
                }
        }

        test("Conversions between layers are mapper classes, injected where they are used") {
            production.classes()
                .withNameEndingWith("Mapper")
                .filter { mapper -> mapper.resideInPackage("hadidi.radio.stations.core..") }
                .assertTrue { mapper ->
                    // The core:ui mappers are shared by every feature, so they are the only public ones.
                    val visibilityIsRight = mapper.hasInternalModifier || mapper.resideInPackage(
                        "hadidi.radio.stations.core.ui..",
                    )
                    visibilityIsRight &&
                        mapper.resideInPackage("..mapper..") &&
                        mapper.functions().filter { function -> function.hasPublicOrDefaultModifier }
                            .all { function -> function.name == "map" }
                }
            production.functions()
                .filter { function ->
                    MAPPING_PACKAGES.any { mappingPackage -> function.resideInPackage(mappingPackage) }
                }
                .assertFalse { function -> function.isExtension && function.name.startsWith("to") }
        }

        test("Background dispatchers are chosen by the DI modules only, and injected everywhere else") {
            production.files
                .filterNot { file -> file.name.endsWith("Module") }
                .assertFalse { file -> HARD_CODED_DISPATCHER.containsMatchIn(file.text) }
        }

        test(
            "Suspend functions let cancellation through: no runCatching, and a broad catch handles CancellationException",
        ) {
            production.functions(includeNested = true, includeLocal = true)
                .filter { function -> function.hasSuspendModifier }
                .assertFalse { function ->
                    SWALLOWING_CATCH.containsMatchIn(function.text) && "CancellationException" !in function.text
                }
        }

        test("In the domain, only the DI module knows Koin: use cases and models stay plain Kotlin") {
            production.files
                .filter { file -> file.packagee?.name?.startsWith("hadidi.radio.stations.core.domain") == true }
                .filterNot { file -> file.name == "DomainModule" }
                .assertFalse { file -> file.imports.any { import -> import.name.startsWith("org.koin") } }
        }

        test("The domain stays free of platform, network and framework types") {
            production.files
                .filter { file -> file.packagee?.name?.startsWith("hadidi.radio.stations.core.domain") == true }
                .assertFalse { file ->
                    file.imports.any { import ->
                        FORBIDDEN_DOMAIN_IMPORTS.any { prefix ->
                            import.name.startsWith(
                                prefix,
                            )
                        }
                    }
                }
        }
    })

// Dispatchers.Main is not listed: it is the UI thread, not a choice a class should leave to its caller.
private val HARD_CODED_DISPATCHER = Regex("""Dispatchers\.(IO|Default|Unconfined)\b""")

// runSuspendCatching (domain) is the runCatching that rethrows cancellation.
private val SWALLOWING_CATCH = Regex("""\brunCatching\s*[({]|catch\s*\([^\n]*?:\s*(Exception|Throwable)\s*\)""")

private val MAPPING_PACKAGES = listOf(
    "hadidi.radio.stations.core.data..",
    "hadidi.radio.stations.core.network..",
    "hadidi.radio.stations.core.ui..",
)

private val FORBIDDEN_DOMAIN_IMPORTS = listOf(
    "android",
    "androidx",
    "platform.",
    "com.apollographql",
    "androidx.compose",
    "co.touchlab.kermit",
)
