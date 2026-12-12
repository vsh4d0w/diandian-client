package com.diandian.bookkeeping

import com.diandian.bookkeeping.core.data.local.UserScopedLocalDataManager
import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.data.sync.SyncManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataInitializer @Inject constructor(
    private val userPreferences: UserPreferences,
    private val userScopedLocalDataManager: UserScopedLocalDataManager,
    private val syncManager: SyncManager,
) {
    suspend fun initializeDefaultData() {
        val currentUid = userPreferences.getUidSync()?.trim().orEmpty()
        if (currentUid.isBlank()) return

        if (!userPreferences.hasSeenUid(currentUid)) {
            // Existing logged-in users upgraded to this version should stay on the normal sync path.
            userPreferences.markUidAsKnown(currentUid)
        }

        userScopedLocalDataManager.ensureCurrentUserDataScope()
        syncManager.ensureCategoryAndAccountBackfillQueued(currentUid)
        syncManager.ensureSyncIdBackfilled(currentUid)
    }
}
