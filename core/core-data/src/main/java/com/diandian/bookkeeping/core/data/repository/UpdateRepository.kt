package com.diandian.bookkeeping.core.data.repository

import android.content.Intent
import android.net.Uri
import com.diandian.bookkeeping.core.model.AppUpdateInfo

interface UpdateRepository {
    fun getCurrentVersionCode(): Long
    fun getCurrentVersionName(): String
    suspend fun getLatestUpdate(): Result<AppUpdateInfo>
    suspend fun downloadUpdate(
        updateInfo: AppUpdateInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): Result<Uri>
    fun canRequestPackageInstalls(): Boolean
    fun createUnknownSourcesIntent(): Intent
    fun createInstallIntent(apkUri: Uri): Intent
}
