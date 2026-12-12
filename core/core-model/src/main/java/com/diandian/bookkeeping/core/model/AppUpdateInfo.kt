package com.diandian.bookkeeping.core.model

data class AppUpdateInfo(
    val versionCode: Long,
    val versionName: String,
    val apkUrl: String,
    val sha256: String,
    val changelog: String,
    val forceUpdate: Boolean,
    val minSupportedVersionCode: Long,
)
