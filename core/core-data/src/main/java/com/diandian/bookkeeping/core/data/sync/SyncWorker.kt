package com.diandian.bookkeeping.core.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.diandian.bookkeeping.core.data.settings.UserPreferences
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import retrofit2.HttpException

class SyncWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            SyncWorkerEntryPoint::class.java,
        )

        // 未登录时跳过同步
        val userPreferences = entryPoint.userPreferences()
        val isLoggedIn = userPreferences.isLoggedIn.first()
        if (!isLoggedIn) {
            return Result.success()
        }

        val syncManager = entryPoint.syncManager()
        return try {
            syncManager.smartSync()
            Result.success()
        } catch (e: Exception) {
            if (e is HttpException && e.code() == 401) {
                Result.success()
            } else if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface SyncWorkerEntryPoint {
        fun syncManager(): SyncManager
        fun userPreferences(): UserPreferences
    }
}
