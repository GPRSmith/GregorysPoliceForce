package com.example.gregoryspoliceforce.fake

import com.example.gregoryspoliceforce.ui.state.ForceDetailUiState
import com.example.gregoryspoliceforce.ui.state.ForceListUiState
import com.example.gregoryspoliceforce.rules.TestDispatcherRule
import com.example.gregoryspoliceforce.ui.PoliceIntent
import com.example.gregoryspoliceforce.ui.PoliceViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PoliceViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun policeViewModel_getForceList_verifyForceListUiStateSuccess() = runTest {

        val policeViewModel = PoliceViewModel(
            policeRepository = FakeNetworkPoliceRepository()
        )

        assertEquals(
            ForceListUiState.Success(FakeDataSource.fakeForceList), policeViewModel.forceListUiState
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun policeViewModel_getForceDetail_verifyForceDetailUiStateSuccess() = runTest {
        val policeViewModel = PoliceViewModel(
            policeRepository = FakeNetworkPoliceRepository()
        )
        policeViewModel.intentChannel.send(PoliceIntent.OnPoliceListClick("leicester"))
        assertEquals(
            ForceDetailUiState.Success(FakeDataSource.fakeForceDetail),
            policeViewModel.forceDetailUiState
        )
    }

    @Test
    fun policeViewModel_getForceList_httpError_showsError() {
        val policeViewModel = PoliceViewModel(policeRepository = RateLimitedPoliceRepository())

        assertEquals(ForceListUiState.Error, policeViewModel.forceListUiState)
    }

    @Test
    fun policeViewModel_getForceDetail_httpError_showsError() {
        val policeViewModel = PoliceViewModel(policeRepository = RateLimitedPoliceRepository())

        policeViewModel.intentChannel.trySend(PoliceIntent.OnPoliceListClick("leicester"))

        assertEquals(ForceDetailUiState.Error, policeViewModel.forceDetailUiState)
    }

    @Test
    fun policeViewModel_openSecondForce_showsLoadingInsteadOfPreviousForce() {
        val repository = ControllablePoliceRepository()
        val policeViewModel = PoliceViewModel(policeRepository = repository)
        policeViewModel.intentChannel.trySend(PoliceIntent.OnPoliceListClick("first"))
        repository.respond("first")
        assertEquals("first", policeViewModel.shownForceId())

        policeViewModel.intentChannel.trySend(PoliceIntent.OnPoliceListClick("second"))
        assertEquals(ForceDetailUiState.Loading, policeViewModel.forceDetailUiState)

        repository.respond("second")
        assertEquals("second", policeViewModel.shownForceId())
    }

    @Test
    fun policeViewModel_lateResponseForPreviousForce_isIgnored() {
        val repository = ControllablePoliceRepository()
        val policeViewModel = PoliceViewModel(policeRepository = repository)
        policeViewModel.intentChannel.trySend(PoliceIntent.OnPoliceListClick("first"))
        policeViewModel.intentChannel.trySend(PoliceIntent.OnPoliceListClick("second"))

        repository.respond("second")
        repository.respond("first")

        assertEquals("second", policeViewModel.shownForceId())
    }

    private fun PoliceViewModel.shownForceId() =
        (forceDetailUiState as? ForceDetailUiState.Success)?.forceDetail?.id
}
