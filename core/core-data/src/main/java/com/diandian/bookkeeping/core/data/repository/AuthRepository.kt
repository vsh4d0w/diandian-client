package com.diandian.bookkeeping.core.data.repository

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isLoggedIn: Flow<Boolean>
    val currentUsername: Flow<String?>
    val currentUid: Flow<String?>
    val currentPhone: Flow<String?>
    val currentAvatarUri: Flow<String?>
    val currentMarked: Flow<Boolean>
    suspend fun register(username: String, phone: String, password: String): Result<String>
    suspend fun login(username: String, password: String): Result<String>
    suspend fun updateAvatarUri(uri: String?)
    suspend fun deactivateCurrentUser(): Result<Unit>
    suspend fun logout()
}
