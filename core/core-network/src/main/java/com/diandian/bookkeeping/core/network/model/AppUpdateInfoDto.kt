package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class AppUpdateInfoDto(
    @SerializedName("version_code") val versionCode: Long = 0L,
    @SerializedName("version_name") val versionName: String = "",
    @SerializedName("apk_url") val apkUrl: String = "",
    @SerializedName("sha256") val sha256: String = "",
    @SerializedName("changelog") val changelog: String = "",
    @SerializedName("force_update") val forceUpdate: Boolean = false,
    @SerializedName("min_supported_version_code") val minSupportedVersionCode: Long = 0L,
)
