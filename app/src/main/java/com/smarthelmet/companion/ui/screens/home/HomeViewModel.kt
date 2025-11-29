package com.smarthelmet.companion.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarthelmet.companion.data.local.entity.HelmetStatus
import com.smarthelmet.companion.data.repository.HelmetStatusRepository
import com.smarthelmet.companion.util.ConnectionMode
import com.smarthelmet.companion.util.ConnectionModeManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Home/Dashboard screen.
 * 
 * Responsibilities:
 * - Observe helmet status from repository
 * - Determine connection mode (online/offline)
 * - Provide UI state to the screen
 * - Start/stop helmet status monitoring
 * 
 * **Architecture:**
 * - Uses StateFlow for reactive UI updates
 * - Depends on HelmetStatusRepository (injected by Hilt)
 * - Transforms repository data into UI-friendly state
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val helmetStatusRepository: HelmetStatusRepository
) : ViewModel() {
    
    /**
     * UI state for the Home screen.
     * 
     * Contains all data needed to render the screen.
     */
    data class HomeUiState(
        val helmetStatus: HelmetStatus? = null,
        val connectionMode: ConnectionMode = ConnectionMode.OFFLINE,
        val isLoading: Boolean = true
    )
    
    /**
     * StateFlow exposing the current UI state.
     * 
     * The UI collects this flow and recomposes when state changes.
     */
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        // Start monitoring helmet status when ViewModel is created
        startMonitoring()
        
        // Observe helmet status and update UI state
        observeHelmetStatus()
    }
    
    /**
     * Start helmet status monitoring.
     * 
     * In production, this would initiate Bluetooth connection to the helmet.
     * In our mock implementation, it starts generating simulated data.
     */
    private fun startMonitoring() {
        viewModelScope.launch {
            helmetStatusRepository.startStatusMonitoring()
        }
    }
    
    /**
     * Observe helmet status from repository and update UI state.
     */
    private fun observeHelmetStatus() {
        viewModelScope.launch {
            helmetStatusRepository.getHelmetStatus()
                .collect { status ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            helmetStatus = status,
                            isLoading = false
                        )
                    }
                }
        }
    }
    
    /**
     * Update connection mode based on network availability.
     * 
     * This should be called when network state changes.
     */
    fun updateConnectionMode(mode: ConnectionMode) {
        _uiState.update { it.copy(connectionMode = mode) }
    }
    
    override fun onCleared() {
        super.onCleared()
        // Stop monitoring when ViewModel is destroyed
        helmetStatusRepository.stopStatusMonitoring()
    }
}
