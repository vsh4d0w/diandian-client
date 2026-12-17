package com.diandian.bookkeeping.feature.entity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.EntityRepository
import com.diandian.bookkeeping.core.model.Entity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EntitySearchUiState(
    val query: String = "",
    val results: List<Entity> = emptyList(),
    val total: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
)

/** M2-03：实体搜索。 */
@HiltViewModel
class EntitySearchViewModel @Inject constructor(
    private val repository: EntityRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EntitySearchUiState())
    val state: StateFlow<EntitySearchUiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun onQueryChanged(query: String) {
        _state.value = _state.value.copy(query = query, isLoading = false, error = null)
        searchJob?.cancel()
        val keyword = query.trim()
        if (keyword.isEmpty()) {
            _state.value = _state.value.copy(results = emptyList(), total = 0, isLoading = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.searchPage(keyword, limit = 30)
                .onSuccess { page ->
                    if (_state.value.query.trim() == keyword) {
                        _state.value = _state.value.copy(
                            results = page.items,
                            total = page.total,
                            isLoading = false,
                            error = null,
                        )
                    }
                }
                .onFailure { error ->
                    if (_state.value.query.trim() == keyword) {
                        _state.value = _state.value.copy(
                            results = emptyList(),
                            total = 0,
                            isLoading = false,
                            error = error.message ?: "搜索失败",
                        )
                    }
                }
        }
    }

    fun clearQuery() = onQueryChanged("")
}
