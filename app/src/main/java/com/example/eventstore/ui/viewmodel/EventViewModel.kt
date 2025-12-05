package com.example.eventstore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.domain.model.Event
import com.example.eventstore.domain.usecase.GetEventsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Event Screen
 * UI state'i yönetir
 */
class EventViewModel(
    private val getEventsUseCase: GetEventsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<EventUiState>(EventUiState.Loading)
    val uiState: StateFlow<EventUiState> = _uiState.asStateFlow()
    
    init {
        loadEvents()
    }
    
    fun loadEvents() {
        viewModelScope.launch {
            _uiState.value = EventUiState.Loading
            try {
                getEventsUseCase().collect { events ->
                    _uiState.value = if (events.isEmpty()) {
                        EventUiState.Empty
                    } else {
                        EventUiState.Success(events)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = EventUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

/**
 * UI State for Event Screen
 */
sealed class EventUiState {
    object Loading : EventUiState()
    object Empty : EventUiState()
    data class Success(val events: List<Event>) : EventUiState()
    data class Error(val message: String) : EventUiState()
}
