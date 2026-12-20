package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.data.local.UserScopedLocalDataManager
import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.data.sync.SyncManager
import com.diandian.bookkeeping.core.network.api.AuthApi
import com.diandian.bookkeeping.core.network.model.LoginRequest
import com.diandian.bookkeeping.core.network.model.RegisterRequest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val userPreferences: UserPreferences,
    private val syncManager: SyncManager,
    private val userScopedLocalDataManager: UserScopedLocalDataManager,
) : AuthRepository {

    override val isLoggedIn: Flow<Boolean> = userPreferences.isLoggedIn
    override val currentUsername: Flow<String?> = userPreferences.username
    override val currentUid: Flow<String?> = userPreferences.uid
    override val currentPhone: Flow<String?> = userPreferences.phone
    override val currentAvatarUri: Flow<String?> = userPreferences.avatarUri
    override val currentMarked: Flow<Boolean> = userPreferences.marked

    override suspend fun register(username: String, phone: String, password: String): Result<String> {
        return try {
            val response = authApi.register(RegisterRequest(username, phone, password))
            val data = response.data
            if (response.code == 0 && data != null) {
                val shouldResetSyncState = userPreferences.getLastUsernameSync() == data.username
                userPreferences.saveLoginInfo(
                    username = data.username,
                    uid = data.uid,
                    phone = data.phone,
                    token = data.token,
                    marked = data.marked,
                    refreshToken = data.refreshToken,
                )
                userScopedLocalDataManager.ensureUserDataScope(data.uid)
                if (shouldResetSyncState) {
                    syncManager.resetSyncStateForUser(data.uid)
                } else {
                    syncManager.ensureCategoryAndAccountBackfillQueued(data.uid)
                }
                userPreferences.markUidAsKnown(data.uid)
                Result.success(data.username)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(username: String, password: String): Result<String> {
        return try {
            val response = authApi.login(LoginRequest(username, password))
            val data = response.data
            if (response.code == 0 && data != null) {
                val firstLoginOnThisDevice = !userPreferences.hasSeenUid(data.uid) &&
                    !userScopedLocalDataManager.hasLocalDataForUser(data.uid)
                val hasLocalBills = userScopedLocalDataManager.hasLocalBillsForUser(UserPreferences.LOCAL_UID)
                userPreferences.saveLoginInfo(
                    username = data.username,
                    uid = data.uid,
                    phone = data.phone,
                    token = data.token,
                    marked = data.marked,
                    refreshToken = data.refreshToken,
                )
                try {
                    if (hasLocalBills) {
                        // 未登录时记的本地账本属于当前设备，登录后并入该账号并等待同步。
                        userScopedLocalDataManager.ensureUserDataScope(data.uid)
                        syncManager.ensureCategoryAndAccountBackfillQueued(data.uid)
                    } else if (firstLoginOnThisDevice) {
                        val restoredFromServer = syncManager.restoreFromServerForFirstLogin(data.uid)
                        if (!restoredFromServer) {
                            userScopedLocalDataManager.ensureDefaultDataForUser(data.uid)
                            syncManager.ensureCategoryAndAccountBackfillQueued(data.uid)
                        }
                    } else {
                        userScopedLocalDataManager.ensureUserDataScope(data.uid)
                        syncManager.ensureCategoryAndAccountBackfillQueued(data.uid)
                    }
                    userPreferences.markUidAsKnown(data.uid)
                    Result.success(data.username)
                } catch (e: Exception) {
                    if (firstLoginOnThisDevice) {
                        userPreferences.clear()
                    }
                    Result.failure(e)
                }
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateAvatarUri(uri: String?) {
        userPreferences.saveAvatarUri(uri)
    }

    override suspend fun deactivateCurrentUser(): Result<Unit> {
        return try {
            val response = authApi.deactivate()
            if (response.code == 0) {
                syncManager.clearLocalData(userPreferences.getUidSync())
                userPreferences.clear()
                userScopedLocalDataManager.ensureCurrentUserDataScope()
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        userPreferences.clear()
        userScopedLocalDataManager.ensureCurrentUserDataScope()
    }
}
