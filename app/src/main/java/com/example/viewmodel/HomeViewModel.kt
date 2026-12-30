package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.EternoDatabase
import com.example.models.DiscoveredBusinessEntity
import com.example.services.DiscoveryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DiscoveryRepository(EternoDatabase.getDatabase(application))

    private val _companies = MutableStateFlow<UiState<List<DiscoveredBusinessEntity>>>(UiState.Loading)
    val companies: StateFlow<UiState<List<DiscoveredBusinessEntity>>> = _companies.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _companies.value = UiState.Loading
        viewModelScope.launch {
            try {
                repository.discoveredBusinesses
                    .onStart { _companies.value = UiState.Loading }
                    .catch { e ->
                        _companies.value = UiState.Error(e.message ?: "Unable to load companies")
                    }
                    .collect { list ->
                        _companies.value = UiState.Success(list.sortedByDescending { it.discoveredAt }.take(20))
                    }
            } catch (e: Exception) {
                _companies.value = UiState.Error(e.message ?: "Unable to load companies")
            }
        }
    }
}
