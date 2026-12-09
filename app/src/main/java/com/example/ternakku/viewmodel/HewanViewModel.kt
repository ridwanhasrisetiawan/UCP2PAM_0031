package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.ServiceLocator
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListState(
    val items: List<Hewan> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val query: String = "",
) {
    val visibleItems: List<Hewan>
        get() = if (query.isBlank()) {
            items
        } else {
            items.filter {
                it.nama.contains(query, ignoreCase = true) ||
                    it.jenis.contains(query, ignoreCase = true) ||
                    it.status.contains(query, ignoreCase = true)
            }
        }
}

class HewanViewModel : ViewModel() {

    private val repository = ServiceLocator.hewanRepository

    private val _state = MutableStateFlow(HewanListState())
    val state: StateFlow<HewanListState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.getAll()) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, items = result.data, error = null)
                }
                is ApiResult.Error -> _state.update {
                    it.copy(loading = false, error = result.message)
                }
            }
        }
    }

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value) }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(message = result.data) }
                    load()
                }
                is ApiResult.Error -> _state.update { it.copy(error = result.message) }
            }
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    fun consumeError() {
        _state.update { it.copy(error = null) }
    }
}
