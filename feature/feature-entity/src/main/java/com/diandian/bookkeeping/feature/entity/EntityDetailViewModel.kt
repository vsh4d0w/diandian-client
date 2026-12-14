package com.diandian.bookkeeping.feature.entity

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.EntityRepository
import com.diandian.bookkeeping.core.model.Entity
import com.diandian.bookkeeping.core.model.Review
import com.diandian.bookkeeping.core.model.ReviewSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EntityDetailUiState(
    val entity: Entity? = null,
    val summary: ReviewSummary? = null,
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

/** M2-03：实体详情。 */
@HiltViewModel
class EntityDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EntityRepository,
) : ViewModel() {

    private val entityId: Long = savedStateHandle.get<Long>("entityId") ?: -1L

    private val _state = MutableStateFlow(EntityDetailUiState())
    val state: StateFlow<EntityDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val entity = repository.getEntity(entityId).getOrElse {
                _state.value = _state.value.copy(isLoading = false, error = it.message ?: "加载失败")
                return@launch
            }
            val summary = repository.getSummary(entityId).getOrNull()
            val reviews = repository.getReviews(entityId, limit = 20).getOrDefault(emptyList())
            _state.value = EntityDetailUiState(
                entity = entity,
                summary = summary,
                reviews = reviews,
                isLoading = false,
            )
        }
    }
}
