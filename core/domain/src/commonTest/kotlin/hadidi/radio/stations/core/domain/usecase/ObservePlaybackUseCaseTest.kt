package hadidi.radio.stations.core.domain.usecase

import app.cash.turbine.test
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.testing.FakePlayerRepository
import hadidi.radio.stations.core.testing.anActivePlayback
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ObservePlaybackUseCaseTest :
    FunSpec({

        val playerRepository = FakePlayerRepository()

        val observePlaybackUseCase = ObservePlaybackUseCase(playerRepository = playerRepository)

        test("Given repeated playbacks, When observing, Then only distinct playbacks are emitted") {
            val playing = anActivePlayback()
            playerRepository.setPlaybackSequence(Playback.Idle, playing, playing)
            observePlaybackUseCase().test {
                awaitItem() shouldBe Playback.Idle
                awaitItem() shouldBe playing
                awaitComplete()
            }
        }
    })
