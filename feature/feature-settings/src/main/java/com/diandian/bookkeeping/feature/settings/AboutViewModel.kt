package com.diandian.bookkeeping.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.UpdateRepository
import com.diandian.bookkeeping.core.model.AppUpdateInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AboutViewModel @Inject constructor(
    private val updateRepository: UpdateRepository,
) : ViewModel() {

    private val currentVersionCode = updateRepository.getCurrentVersionCode()

    private val _uiState = MutableStateFlow(
        AboutUiState(
            currentVersionName = updateRepository.getCurrentVersionName(),
            currentVersionCode = currentVersionCode,
        )
    )
    val uiState: StateFlow<AboutUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _launchIntent = MutableSharedFlow<Intent>()
    val launchIntent: SharedFlow<Intent> = _launchIntent.asSharedFlow()

    fun checkForUpdate() {
        val currentStatus = _uiState.value.updateStatus
        if (currentStatus is AboutUpdateStatus.Checking || currentStatus is AboutUpdateStatus.Downloading) {
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(updateStatus = AboutUpdateStatus.Checking)

            updateRepository.getLatestUpdate()
                .onSuccess { updateInfo ->
                    _uiState.value = if (updateInfo.versionCode > currentVersionCode) {
                        _uiState.value.copy(updateStatus = AboutUpdateStatus.Available(updateInfo))
                    } else {
                        _uiState.value.copy(updateStatus = AboutUpdateStatus.UpToDate)
                    }
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        updateStatus = AboutUpdateStatus.Error(
                            updateInfo = extractUpdateInfo(currentStatus),
                            message = error.message ?: "检查更新失败",
                        )
                    )
                }
        }
    }

    fun downloadUpdate() {
        val updateInfo = extractUpdateInfo(_uiState.value.updateStatus) ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                updateStatus = AboutUpdateStatus.Downloading(
                    updateInfo = updateInfo,
                    downloadedBytes = 0L,
                    totalBytes = 0L,
                )
            )

            updateRepository.downloadUpdate(updateInfo) { downloadedBytes, totalBytes ->
                _uiState.value = _uiState.value.copy(
                    updateStatus = AboutUpdateStatus.Downloading(
                        updateInfo = updateInfo,
                        downloadedBytes = downloadedBytes,
                        totalBytes = totalBytes,
                    )
                )
            }.onSuccess { apkUri ->
                _uiState.value = _uiState.value.copy(
                    updateStatus = AboutUpdateStatus.ReadyToInstall(
                        updateInfo = updateInfo,
                        apkUri = apkUri,
                    )
                )
                _messages.emit("安装包下载完成")
                if (updateRepository.canRequestPackageInstalls()) {
                    // 下载校验通过后直接拉起系统安装界面，无需再点一次按钮。
                    _launchIntent.emit(updateRepository.createInstallIntent(apkUri))
                } else {
                    // 未授予“安装未知应用”权限：先跳转系统设置，返回后仍可点击“安装更新”重试。
                    _messages.emit("请先在系统设置中允许“安装未知应用”，再点击“安装更新”")
                    _launchIntent.emit(updateRepository.createUnknownSourcesIntent())
                }
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    updateStatus = AboutUpdateStatus.Error(
                        updateInfo = updateInfo,
                        message = error.message ?: "下载更新失败",
                    )
                )
            }
        }
    }

    fun installUpdate() {
        val readyState = _uiState.value.updateStatus as? AboutUpdateStatus.ReadyToInstall ?: return
        viewModelScope.launch {
            if (!updateRepository.canRequestPackageInstalls()) {
                _messages.emit("请先允许安装未知应用，然后再次点击安装更新")
                _launchIntent.emit(updateRepository.createUnknownSourcesIntent())
                return@launch
            }

            _launchIntent.emit(updateRepository.createInstallIntent(readyState.apkUri))
        }
    }

    private fun extractUpdateInfo(
        status: AboutUpdateStatus,
    ): AppUpdateInfo? = when (status) {
        is AboutUpdateStatus.Available -> status.updateInfo
        is AboutUpdateStatus.Downloading -> status.updateInfo
        is AboutUpdateStatus.ReadyToInstall -> status.updateInfo
        is AboutUpdateStatus.Error -> status.updateInfo
        AboutUpdateStatus.Idle,
        AboutUpdateStatus.Checking,
        AboutUpdateStatus.UpToDate,
        -> null
    }
}

data class AboutUiState(
    val currentVersionName: String,
    val currentVersionCode: Long,
    val updateStatus: AboutUpdateStatus = AboutUpdateStatus.Idle,
)

sealed interface AboutUpdateStatus {
    data object Idle : AboutUpdateStatus
    data object Checking : AboutUpdateStatus
    data object UpToDate : AboutUpdateStatus
    data class Available(val updateInfo: AppUpdateInfo) : AboutUpdateStatus
    data class Downloading(
        val updateInfo: AppUpdateInfo,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : AboutUpdateStatus

    data class ReadyToInstall(
        val updateInfo: AppUpdateInfo,
        val apkUri: Uri,
    ) : AboutUpdateStatus

    data class Error(
        val updateInfo: AppUpdateInfo?,
        val message: String,
    ) : AboutUpdateStatus
}
