package com.diandian.bookkeeping.feature.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.sync.AdvancedSyncResult
import com.diandian.bookkeeping.core.data.sync.SyncDirection
import com.diandian.bookkeeping.core.data.sync.SyncManager
import com.diandian.bookkeeping.core.data.sync.SyncState
import com.diandian.bookkeeping.core.data.sync.SyncStatusSnapshot
import com.diandian.bookkeeping.core.data.sync.SmartSyncDecision
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SyncViewModel @Inject constructor(
    private val syncManager: SyncManager,
) : ViewModel() {

    val syncState: StateFlow<SyncState> = syncManager.syncState
    val statusSnapshot: StateFlow<SyncStatusSnapshot> = syncManager.statusSnapshot
    val lastDecision: StateFlow<SmartSyncDecision?> = syncManager.lastDecision
    val lastAdvancedResult: StateFlow<AdvancedSyncResult?> = syncManager.lastAdvancedResult

    val pendingCount: StateFlow<Int> = syncManager.pendingCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        refreshStatus()
    }

    fun onSmartSyncClick() {
        viewModelScope.launch {
            try {
                syncManager.smartSync()
            } catch (_: Exception) {
                // SyncManager 已设置 SyncState.Error，这里只需捕获避免崩溃
            } finally {
                syncManager.refreshStatusSnapshot()
            }
        }
    }

    fun onAdvancedSyncClick(direction: SyncDirection) {
        viewModelScope.launch {
            try {
                syncManager.sync(direction)
            } catch (_: Exception) {
                // SyncManager 已设置 SyncState.Error，这里只需捕获避免崩溃
            } finally {
                syncManager.refreshStatusSnapshot()
            }
        }
    }

    fun refreshStatus() {
        viewModelScope.launch {
            syncManager.refreshStatusSnapshot()
        }
    }
}
