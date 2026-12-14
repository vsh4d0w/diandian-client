package com.diandian.bookkeeping.feature.entity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.EntityRepository
import com.diandian.bookkeeping.core.model.Entity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EntitySearchUiState(
    val query: String = "",
    val results: List<Entity> = emptyList(),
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

    fun onQueryChanged(query: String) {
        _state.value = _state.value.copy(query = query)
        if (query.isBlank()) {
            _state.value = _state.value.copy(results = emptyList(), error = null)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.search(query, limit = 30)
                .onSuccess { results ->
                    _state.value = _state.value.copy(results = results, isLoading = false)
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = error.message ?: "搜索失败",
                    )
                }
        }
    }
}
