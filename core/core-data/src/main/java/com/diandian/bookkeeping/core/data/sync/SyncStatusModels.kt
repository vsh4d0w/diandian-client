package com.diandian.bookkeeping.core.data.sync

data class SyncEntityCounts(
    val billCount: Int = 0,
    val categoryCount: Int = 0,
    val accountCount: Int = 0,
) {
    val totalCount: Int
        get() = billCount + categoryCount + accountCount
}

data class LocalSyncStatus(
    val ownerUid: String = "",
    val hasData: Boolean = false,
    val hasPendingChanges: Boolean = false,
    val pendingCount: Int = 0,
    val lastSyncTime: Long = 0L,
    val lastAckServerVersion: Int = 0,
    val lastPulledServerVersion: Int = 0,
    val counts: SyncEntityCounts = SyncEntityCounts(),
) {
    val lastKnownServerVersion: Int
        get() = maxOf(lastAckServerVersion, lastPulledServerVersion)
}

data class RemoteSyncStatus(
    val serverVersion: Int = 0,
    val lastUpdated: Long = 0L,
    val hasData: Boolean = false,
    val counts: SyncEntityCounts = SyncEntityCounts(),
)

data class SyncStatusSnapshot(
    val local: LocalSyncStatus = LocalSyncStatus(),
    val remote: RemoteSyncStatus? = null,
    val remoteErrorMessage: String? = null,
)

enum class SmartSyncAction {
    ALREADY_UP_TO_DATE,
    RESTORE_LOCAL_FROM_CLOUD,
    INITIALIZE_CLOUD_FROM_LOCAL,
    PUSH_LOCAL_CHANGES,
    PULL_REMOTE_CHANGES,
    MERGE_LOCAL_AND_REMOTE,
}

data class SmartSyncDecision(
    val action: SmartSyncAction,
    val reason: String,
    val local: LocalSyncStatus,
    val remote: RemoteSyncStatus,
) {
    val label: String
        get() = when (action) {
            SmartSyncAction.ALREADY_UP_TO_DATE -> "已是最新"
            SmartSyncAction.RESTORE_LOCAL_FROM_CLOUD -> "从云端恢复本机"
            SmartSyncAction.INITIALIZE_CLOUD_FROM_LOCAL -> "用本机初始化云端"
            SmartSyncAction.PUSH_LOCAL_CHANGES -> "上传本机变更"
            SmartSyncAction.PULL_REMOTE_CHANGES -> "拉取云端更新"
            SmartSyncAction.MERGE_LOCAL_AND_REMOTE -> "合并本机与云端"
        }
}

data class AdvancedSyncResult(
    val action: String,
    val timestamp: Long,
    val billCount: Int = 0,
    val categoryCount: Int = 0,
    val accountCount: Int = 0,
)
