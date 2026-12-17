package com.diandian.bookkeeping.core.network.config

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class ServerConfig(
    val host: String,
    val port: Int,
) {
    val address: String get() = "$host:$port"
}

/**
 * 云同步服务器地址只保存在本机，由用户在“云同步”页面手动填写。
 */
@Singleton
class ServerConfigStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var current: ServerConfig? = readConfig()

    fun get(): ServerConfig? = current

    fun save(rawHost: String, rawPort: String): Result<ServerConfig> {
        val host = rawHost.trim()
            .replace('。', '.')
            .replace('．', '.')
            .removePrefix("http://")
            .removePrefix("https://")
            .trimEnd('/')
        val port = rawPort.trim().toIntOrNull()

        if (host.isBlank()) {
            return Result.failure(IllegalArgumentException("请输入服务器 IP 或主机名"))
        }
        if (!HOST_PATTERN.matches(host)) {
            return Result.failure(IllegalArgumentException("服务器地址格式不正确，请只填写 IP 或主机名"))
        }
        if (port == null || port !in 1..65535) {
            return Result.failure(IllegalArgumentException("端口必须是 1-65535 之间的数字"))
        }

        val config = ServerConfig(host = host, port = port)
        prefs.edit()
            .putString(KEY_HOST, host)
            .putInt(KEY_PORT, port)
            .apply()
        current = config
        return Result.success(config)
    }

    fun clear() {
        prefs.edit().clear().apply()
        current = null
    }

    private fun readConfig(): ServerConfig? {
        val host = prefs.getString(KEY_HOST, null)?.trim().orEmpty()
        val port = prefs.getInt(KEY_PORT, 0)
        if (host.isBlank() || port !in 1..65535) return null
        return ServerConfig(host = host, port = port)
    }

    private companion object {
        const val PREFS_NAME = "server_config"
        const val KEY_HOST = "host"
        const val KEY_PORT = "port"
        val HOST_PATTERN = Regex("^[A-Za-z0-9](?:[A-Za-z0-9.-]*[A-Za-z0-9])?$")
    }
}
