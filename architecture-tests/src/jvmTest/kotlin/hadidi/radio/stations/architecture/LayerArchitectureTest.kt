package hadidi.radio.stations.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import io.kotest.core.spec.style.FunSpec

class LayerArchitectureTest :
    FunSpec({

        test("Modules only depend on the layers they are allowed to see, and features never see each other") {
            Konsist
                .scopeFromProduction()
                .assertArchitecture {
                    val android = Layer(name = "android app", rootPackage = "hadidi.radio.stations.android..")
                    val shared = Layer(name = "shared", rootPackage = "hadidi.radio.stations.shared..")
                    val stations = Layer(
                        name = "stations feature",
                        rootPackage = "hadidi.radio.stations.feature.stations..",
                    )
                    val replays = Layer(
                        name = "replays feature",
                        rootPackage = "hadidi.radio.stations.feature.replays..",
                    )
                    val player = Layer(name = "player feature", rootPackage = "hadidi.radio.stations.feature.player..")
                    val ui = Layer(name = "ui", rootPackage = "hadidi.radio.stations.core.ui..")
                    val designSystem = Layer(
                        name = "design system",
                        rootPackage = "hadidi.radio.stations.core.designsystem..",
                    )
                    val data = Layer(name = "data", rootPackage = "hadidi.radio.stations.core.data..")
                    val database = Layer(name = "database", rootPackage = "hadidi.radio.stations.core.database..")
                    val network = Layer(name = "network", rootPackage = "hadidi.radio.stations.core.network..")
                    val audio = Layer(name = "player engine", rootPackage = "hadidi.radio.stations.core.player..")
                    val testing = Layer(name = "testing", rootPackage = "hadidi.radio.stations.core.testing..")
                    val domain = Layer(name = "domain", rootPackage = "hadidi.radio.stations.core.domain..")

                    android.dependsOn(shared)
                    shared.dependsOn(stations, replays, player, ui, designSystem, data, network, domain)
                    stations.dependsOn(ui, designSystem, domain)
                    replays.dependsOn(ui, designSystem, domain)
                    player.dependsOn(ui, designSystem, domain)
                    ui.dependsOn(designSystem, domain)
                    data.dependsOn(domain, database, network, audio)
                    testing.dependsOn(domain)
                    domain.dependsOnNothing()
                    designSystem.dependsOnNothing()
                    database.dependsOnNothing()
                    network.dependsOnNothing()
                    audio.dependsOnNothing()
                }
        }
    })
