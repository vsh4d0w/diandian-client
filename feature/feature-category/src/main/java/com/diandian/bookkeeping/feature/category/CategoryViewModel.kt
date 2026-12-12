package com.diandian.bookkeeping.feature.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.ui.component.IconMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val billRepository: BillRepository,
) : ViewModel() {

    private val _selectedType = MutableStateFlow(BillType.EXPENSE)
    val selectedType: StateFlow<BillType> = _selectedType

    val categories: StateFlow<List<Category>> = _selectedType
        .flatMapLatest { type -> categoryRepository.getCategoriesByType(type) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog

    private val _addParentId = MutableStateFlow(Category.ROOT_PARENT_ID)
    val addParentId: StateFlow<Long> = _addParentId

    private val _showEditDialog = MutableStateFlow(false)
    val showEditDialog: StateFlow<Boolean> = _showEditDialog

    private val _showDeleteDialog = MutableStateFlow(false)
    val showDeleteDialog: StateFlow<Boolean> = _showDeleteDialog

    private val _editingCategory = MutableStateFlow<Category?>(null)
    val editingCategory: StateFlow<Category?> = _editingCategory

    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError: StateFlow<String?> = _deleteError

    private val _expandedPrimaryIds = MutableStateFlow<Set<Long>>(emptySet())
    val expandedPrimaryIds: StateFlow<Set<Long>> = _expandedPrimaryIds

    fun onTypeChanged(type: BillType) {
        _selectedType.value = type
        _expandedPrimaryIds.value = emptySet()
    }

    fun onShowAddDialog(parentId: Long = Category.ROOT_PARENT_ID) {
        _addParentId.value = parentId
        _showAddDialog.value = true
    }

    fun onDismissAddDialog() {
        _showAddDialog.value = false
        _addParentId.value = Category.ROOT_PARENT_ID
    }

    fun onShowEditDialog(category: Category) {
        _editingCategory.value = category
        _showEditDialog.value = true
    }

    fun onDismissEditDialog() {
        _showEditDialog.value = false
        _editingCategory.value = null
    }

    fun onShowDeleteDialog(category: Category) {
        _editingCategory.value = category
        _deleteError.value = null
        _showDeleteDialog.value = true
    }

    fun onDismissDeleteDialog() {
        _showDeleteDialog.value = false
        _editingCategory.value = null
        _deleteError.value = null
    }

    fun addCategory(name: String, icon: String, parentId: Long) {
        viewModelScope.launch {
            val maxSort = categoryRepository.getMaxSortOrder(_selectedType.value, parentId)
            val category = Category(
                name = resolveCategoryName(name, icon),
                icon = icon,
                type = _selectedType.value,
                sortOrder = maxSort + 1,
                isDefault = false,
                parentId = parentId,
            )
            categoryRepository.insertCategory(category)
            _showAddDialog.value = false
            _addParentId.value = Category.ROOT_PARENT_ID
        }
    }

    fun updateCategory(name: String, icon: String, parentId: Long) {
        viewModelScope.launch {
            val category = _editingCategory.value ?: return@launch
            categoryRepository.updateCategory(
                category.copy(
                    name = resolveCategoryName(name, icon),
                    icon = icon,
                    parentId = parentId,
                )
            )
            _showEditDialog.value = false
            _editingCategory.value = null
        }
    }

    fun deleteCategory() {
        viewModelScope.launch {
            val category = _editingCategory.value ?: return@launch
            if (categories.value.any { it.parentId == category.id }) {
                _deleteError.value = "该分类下还有二级分类，无法删除"
                return@launch
            }
            val count = billRepository.countBillsByCategoryId(category.id)
            if (count > 0) {
                _deleteError.value = "该分类下有 $count 条账单，无法删除"
            } else {
                categoryRepository.deleteCategory(category)
                _showDeleteDialog.value = false
                _editingCategory.value = null
            }
        }
    }

    fun moveCategoryUp(category: Category, currentList: List<Category>) {
        val siblings = currentList.filter { it.parentId == category.parentId }
        val index = siblings.indexOf(category)
        if (index <= 0) return
        val target = siblings[index - 1]
        viewModelScope.launch {
            categoryRepository.swapSortOrder(category, target)
        }
    }

    fun moveCategoryDown(category: Category, currentList: List<Category>) {
        val siblings = currentList.filter { it.parentId == category.parentId }
        val index = siblings.indexOf(category)
        if (index < 0 || index >= siblings.size - 1) return
        val target = siblings[index + 1]
        viewModelScope.launch {
            categoryRepository.swapSortOrder(category, target)
        }
    }

    fun togglePrimaryExpanded(categoryId: Long) {
        _expandedPrimaryIds.value = _expandedPrimaryIds.value.toMutableSet().apply {
            if (!add(categoryId)) remove(categoryId)
        }
    }

    private fun resolveCategoryName(name: String, icon: String): String {
        val trimmedName = name.trim()
        return if (trimmedName.isNotBlank()) trimmedName else IconMapper.getIconLabel(icon)
    }
}
