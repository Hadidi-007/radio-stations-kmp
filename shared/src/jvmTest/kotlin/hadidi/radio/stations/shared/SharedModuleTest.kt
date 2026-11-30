package hadidi.radio.stations.shared

import androidx.lifecycle.SavedStateHandle
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.definition.BeanDefinition
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication

/**
 * Each layer is tested on its own; this test checks they still fit together. It starts the real
 * composition root with the JVM platform pieces (in-memory database, silent player) and resolves
 * every definition, so a missing binding or a new constructor parameter fails here instead of
 * crashing the app when a tab opens. ViewModels get the SavedStateHandle that koinViewModel gives them.
 * Definitions written as lambdas (Apollo client, Room) are resolved too, which a static check of
 * constructors would not see.
 */
@OptIn(KoinInternalApi::class)
class SharedModuleTest :
    FunSpec({

        beforeTest {
            // ViewModels start collecting on Dispatchers.Main; a paused dispatcher keeps them idle.
            Dispatchers.setMain(StandardTestDispatcher())
        }

        afterTest {
            Dispatchers.resetMain()
        }

        test("Given the app graph, When resolving every definition and binding, Then each one can be created") {
            val application = koinApplication { modules(sharedModule) }
            try {
                val koin = application.koin
                val definitions: List<BeanDefinition<*>> =
                    koin.instanceRegistry.instances.values.map { factory -> factory.beanDefinition }.distinct()

                val failures = definitions.flatMap { definition ->
                    (listOf(definition.primaryType) + definition.secondaryTypes).mapNotNull { type ->
                        runCatching {
                            koin.get<Any>(
                                clazz = type,
                                qualifier = definition.qualifier,
                            ) { parametersOf(SavedStateHandle()) }
                        }
                            .exceptionOrNull()
                            ?.let { error ->
                                val rootCause = generateSequence(error, Throwable::cause).last()
                                "${type.qualifiedName}: ${rootCause.message}"
                            }
                    }
                }

                failures.shouldBeEmpty()
                definitions.map { definition -> definition.primaryType.simpleName } shouldContainAll listOf(
                    "StationsViewModel",
                    "ReplaysViewModel",
                    "PlayerViewModel",
                    "ResumePointsRecorder",
                    "ApolloClient",
                    "ResumePointDao",
                )
            } finally {
                application.close()
            }
        }
    })
