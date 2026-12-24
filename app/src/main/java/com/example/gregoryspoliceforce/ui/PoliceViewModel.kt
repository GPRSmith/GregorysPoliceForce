package com.example.gregoryspoliceforce.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gregoryspoliceforce.state.*
import com.example.gregoryspoliceforce.data.model.Force
import com.example.gregoryspoliceforce.ui.state.ForceDetailUiState
import com.example.gregoryspoliceforce.ui.state.ForceListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PoliceViewModel @Inject constructor(private val policeRepository: PoliceRepository) :
    ViewModel() {

    var forceListUiState: ForceListUiState by mutableStateOf(ForceListUiState.Loading)
        private set
    var forceDetailUiState: ForceDetailUiState by mutableStateOf(ForceDetailUiState.Loading)
        private set

    private var forceDetailJob: Job? = null

    private fun getForceList(): List<Force> {
        var listResult: List<Force> = ArrayList()
        viewModelScope.launch {
            try {
                listResult = policeRepository.getForceList()
                forceListUiState = if (listResult.isEmpty()) {
                    ForceListUiState.Error
                } else {
                    ForceListUiState.Success(forceList = listResult)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                forceListUiState = ForceListUiState.Error

            }
        }
        return listResult
    }


    val intentChannel = Channel<PoliceIntent>(Channel.UNLIMITED)
    private fun processIntent() {
        viewModelScope.launch {
            intentChannel.consumeAsFlow().collect {
                when (it) {
                    is PoliceIntent.OnPoliceListClick -> getSpecificForceIntent(it.force)
                }
            }

        }
    }

    private fun getSpecificForceIntent(force: String) {
        // Drop any earlier request, so a slow response can't replace the force opened last
        forceDetailJob?.cancel()
        forceDetailUiState = ForceDetailUiState.Loading
        forceDetailJob = viewModelScope.launch {
            try {
                val forceDetail = policeRepository.getSpecificForce(force)
                if (forceDetail.name.isNullOrBlank()) {
                    forceDetailUiState = ForceDetailUiState.Error
                } else {
                    forceDetailUiState = ForceDetailUiState.Success(forceDetail = forceDetail)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                forceDetailUiState = ForceDetailUiState.Error

            }
        }
    }

    init {
        processIntent()
        getForceList()
    }
}
