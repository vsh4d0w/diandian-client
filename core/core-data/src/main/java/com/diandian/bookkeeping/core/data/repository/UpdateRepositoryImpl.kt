package com.diandian.bookkeeping.core.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.diandian.bookkeeping.core.model.AppUpdateInfo
import com.diandian.bookkeeping.core.network.api.UpdateApi
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class UpdateRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val updateApi: UpdateApi,
) : UpdateRepository {

    override fun getCurrentVersionCode(): Long {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        return PackageInfoCompat.getLongVersionCode(packageInfo)
    }

    override fun getCurrentVersionName(): String {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        return packageInfo.versionName ?: "未知版本"
    }

    override suspend fun getLatestUpdate(): Result<AppUpdateInfo> {
        return try {
            val response = updateApi.getLatestUpdate()
            Result.success(
                AppUpdateInfo(
                    versionCode = response.versionCode,
                    versionName = response.versionName,
                    apkUrl = response.apkUrl,
                    sha256 = response.sha256,
                    changelog = response.changelog,
                    forceUpdate = response.forceUpdate,
                    minSupportedVersionCode = response.minSupportedVersionCode,
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun downloadUpdate(
        updateInfo: AppUpdateInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        if (updateInfo.apkUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("更新地址为空"))
        }
        if (updateInfo.sha256.isBlank()) {
            return@withContext Result.failure(IllegalStateException("服务端未提供安装包摘要"))
        }

        val updateDir = File(context.filesDir, "updates").apply { mkdirs() }
        val apkFile = File(updateDir, "diandian-update-${updateInfo.versionCode}.apk")
        val tempFile = File(updateDir, "diandian-update-${updateInfo.versionCode}.apk.part")

        updateDir.listFiles()
            ?.filter { it != apkFile && it != tempFile }
            ?.forEach { it.delete() }

        if (tempFile.exists()) {
            tempFile.delete()
        }

        return@withContext try {
            val connection = (URL(updateInfo.apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                instanceFollowRedirects = true
                doInput = true
                connect()
            }

            try {
                if (connection.responseCode !in 200..299) {
                    return@withContext Result.failure(
                        IllegalStateException("下载失败，HTTP ${connection.responseCode}")
                    )
                }

                val totalBytes = connection.contentLengthLong
                val digest = MessageDigest.getInstance("SHA-256")

                connection.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(BUFFER_SIZE)
                        var downloadedBytes = 0L
                        while (true) {
                            val readCount = input.read(buffer)
                            if (readCount < 0) break
                            output.write(buffer, 0, readCount)
                            digest.update(buffer, 0, readCount)
                            downloadedBytes += readCount
                            onProgress(downloadedBytes, totalBytes)
                        }
                        output.flush()
                    }
                }

                val actualSha256 = digest.digest().joinToString(separator = "") { byte ->
                    "%02x".format(byte)
                }
                val expectedSha256 = updateInfo.sha256.trim().lowercase()

                if (actualSha256 != expectedSha256) {
                    tempFile.delete()
                    return@withContext Result.failure(
                        IllegalStateException("安装包校验失败，请重新下载")
                    )
                }

                if (apkFile.exists()) {
                    apkFile.delete()
                }

                if (!tempFile.renameTo(apkFile)) {
                    tempFile.copyTo(apkFile, overwrite = true)
                    tempFile.delete()
                }

                val apkUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile,
                )
                Result.success(apkUri)
            } finally {
                connection.disconnect()
            }
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }

    override fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    override fun createUnknownSourcesIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    override fun createInstallIntent(apkUri: Uri): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, APK_MIME_TYPE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private companion object {
        const val APK_MIME_TYPE = "application/vnd.android.package-archive"
        const val BUFFER_SIZE = 8 * 1024
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 30_000
    }
}
