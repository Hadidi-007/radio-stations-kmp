package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.testing.FakeBrandsRepository
import hadidi.radio.stations.core.testing.aBrand
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.result.shouldBeFailure
import io.kotest.matchers.result.shouldBeSuccess
import io.kotest.matchers.shouldBe
import kotlin.coroutines.cancellation.CancellationException

class GetBrandsUseCaseTest :
    FunSpec({

        isolationMode = IsolationMode.InstancePerRoot

        val brandsRepository = FakeBrandsRepository()

        val getBrandsUseCase = GetBrandsUseCase(brandsRepository = brandsRepository)

        listOf(true, false).forEach { forceRefresh ->
            test(
                "Given the API returns brands, When requested with forceRefresh=$forceRefresh, Then brands are returned",
            ) {
                val brands = listOf(aBrand())
                brandsRepository.brands = brands
                val result = getBrandsUseCase(forceRefresh)
                result shouldBeSuccess brands
                brandsRepository.requests shouldBe listOf(forceRefresh)
            }
        }

        test("Given the API fails, When brands are requested, Then a failure is returned instead of throwing") {
            brandsRepository.failure = IllegalStateException("network")
            getBrandsUseCase(forceRefresh = false).shouldBeFailure()
        }

        test("Given the caller is cancelled, When brands are requested, Then the cancellation is propagated") {
            brandsRepository.failure = CancellationException("cancelled")
            shouldThrow<CancellationException> { getBrandsUseCase(forceRefresh = false) }
        }
    })
