package com.diandian.bookkeeping.core.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val usernameKey = stringPreferencesKey("username")
    private val lastUsernameKey = stringPreferencesKey("last_username")
    private val uidKey = stringPreferencesKey("uid")
    private val phoneKey = stringPreferencesKey("phone")
    private val avatarUriKey = stringPreferencesKey("avatar_uri")
    private val tokenKey = stringPreferencesKey("token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val markedKey = booleanPreferencesKey("marked")
    private val isLoggedInKey = booleanPreferencesKey("is_logged_in")
    private val knownUidsKey = stringSetPreferencesKey("known_uids")
    private val deviceIdKey = stringPreferencesKey("device_id")
    private val homeAmountHiddenByDefaultKey = booleanPreferencesKey("home_amount_hidden_by_default")
    private val assetAmountHiddenByDefaultKey = booleanPreferencesKey("asset_amount_hidden_by_default")
    private val hasSeenOnboardingKey = booleanPreferencesKey("has_seen_onboarding")

    val isLoggedIn: Flow<Boolean> = context.userDataStore.data.map { prefs ->
        prefs[isLoggedInKey] ?: false
    }

    val username: Flow<String?> = context.userDataStore.data.map { prefs ->
        prefs[usernameKey]
    }

    val uid: Flow<String?> = context.userDataStore.data.map { prefs ->
        prefs[uidKey]?.takeIf { it.isNotBlank() } ?: LOCAL_UID
    }

    val phone: Flow<String?> = context.userDataStore.data.map { prefs ->
        prefs[phoneKey]
    }

    val avatarUri: Flow<String?> = context.userDataStore.data.map { prefs ->
        prefs[avatarUriKey]
    }

    val token: Flow<String?> = context.userDataStore.data.map { prefs ->
        prefs[tokenKey]
    }

    val marked: Flow<Boolean> = context.userDataStore.data.map { prefs ->
        prefs[markedKey] ?: false
    }

    val homeAmountHiddenByDefault: Flow<Boolean> = context.userDataStore.data.map { prefs ->
        prefs[homeAmountHiddenByDefaultKey] ?: false
    }

    val assetAmountHiddenByDefault: Flow<Boolean> = context.userDataStore.data.map { prefs ->
        prefs[assetAmountHiddenByDefaultKey] ?: false
    }

    val hasSeenOnboarding: Flow<Boolean> = context.userDataStore.data.map { prefs ->
        prefs[hasSeenOnboardingKey] ?: false
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        context.userDataStore.edit { prefs ->
            prefs[hasSeenOnboardingKey] = seen
        }
    }

    /**
     * 同步读取 token，供 OkHttp 拦截器使用
     */
    fun getTokenSync(): String? {
        return runBlocking {
            context.userDataStore.data.first()[tokenKey]
        }
    }

    fun getRefreshTokenSync(): String? {
        return runBlocking {
            context.userDataStore.data.first()[refreshTokenKey]
        }
    }

    suspend fun saveTokens(token: String, refreshToken: String?) {
        context.userDataStore.edit { prefs ->
            prefs[tokenKey] = token
            if (refreshToken.isNullOrBlank()) {
                prefs.remove(refreshTokenKey)
            } else {
                prefs[refreshTokenKey] = refreshToken
            }
        }
    }

    fun getUsernameSync(): String? {
        return runBlocking {
            context.userDataStore.data.first()[usernameKey]
        }
    }

    fun getUidSync(): String? {
        return runBlocking {
            context.userDataStore.data.first()[uidKey]?.takeIf { it.isNotBlank() } ?: LOCAL_UID
        }
    }

    fun getLastUsernameSync(): String? {
        return runBlocking {
            context.userDataStore.data.first()[lastUsernameKey]
        }
    }

    fun getDeviceId(): String {
        return runBlocking {
            val existing = context.userDataStore.data.first()[deviceIdKey]
            if (!existing.isNullOrBlank()) return@runBlocking existing
            val newId = UUID.randomUUID().toString()
            context.userDataStore.edit { prefs -> prefs[deviceIdKey] = newId }
            newId
        }
    }

    fun getLastAckServerVersionSync(uid: String? = getUidSync()): Int {
        val normalizedUid = uid.trimmedUid()
        if (normalizedUid.isBlank()) return 0
        return runBlocking {
            context.userDataStore.data.first()[lastAckServerVersionKey(normalizedUid)] ?: 0
        }
    }

    fun getLastPulledServerVersionSync(uid: String? = getUidSync()): Int {
        val normalizedUid = uid.trimmedUid()
        if (normalizedUid.isBlank()) return 0
        return runBlocking {
            context.userDataStore.data.first()[lastPulledServerVersionKey(normalizedUid)] ?: 0
        }
    }

    suspend fun saveLastAckServerVersion(version: Int, uid: String? = getUidSync()) {
        val normalizedUid = uid.trimmedUid()
        if (normalizedUid.isBlank()) return

        context.userDataStore.edit { prefs ->
            prefs[lastAckServerVersionKey(normalizedUid)] = version.coerceAtLeast(0)
        }
    }

    suspend fun saveLastPulledServerVersion(version: Int, uid: String? = getUidSync()) {
        val normalizedUid = uid.trimmedUid()
        if (normalizedUid.isBlank()) return

        context.userDataStore.edit { prefs ->
            prefs[lastPulledServerVersionKey(normalizedUid)] = version.coerceAtLeast(0)
        }
    }

    suspend fun clearSyncVersionState(uid: String? = getUidSync()) {
        val normalizedUid = uid.trimmedUid()
        if (normalizedUid.isBlank()) return

        context.userDataStore.edit { prefs ->
            prefs.remove(lastAckServerVersionKey(normalizedUid))
            prefs.remove(lastPulledServerVersionKey(normalizedUid))
        }
    }

    suspend fun hasSeenUid(uid: String): Boolean {
        val normalizedUid = uid.trim()
        if (normalizedUid.isBlank()) return false
        return context.userDataStore.data.first()[knownUidsKey]
            ?.contains(normalizedUid)
            ?: false
    }

    suspend fun markUidAsKnown(uid: String) {
        val normalizedUid = uid.trim()
        if (normalizedUid.isBlank()) return

        context.userDataStore.edit { prefs ->
            val knownUids = prefs[knownUidsKey].orEmpty()
            prefs[knownUidsKey] = knownUids + normalizedUid
        }
    }

    suspend fun saveLoginInfo(
        username: String,
        uid: String,
        phone: String,
        token: String,
        marked: Boolean,
        refreshToken: String? = null,
    ) {
        context.userDataStore.edit { prefs ->
            val previousUid = prefs[uidKey]
            prefs[usernameKey] = username
            prefs[lastUsernameKey] = username
            prefs[uidKey] = uid
            prefs[phoneKey] = phone
            prefs[tokenKey] = token
            prefs[markedKey] = marked
            prefs[isLoggedInKey] = true
            if (refreshToken.isNullOrBlank()) {
                prefs.remove(refreshTokenKey)
            } else {
                prefs[refreshTokenKey] = refreshToken
            }
            if (previousUid != null && previousUid != uid) {
                prefs.remove(avatarUriKey)
            }
        }
    }

    suspend fun saveAvatarUri(uri: String?) {
        context.userDataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(avatarUriKey)
            } else {
                prefs[avatarUriKey] = uri
            }
        }
    }

    suspend fun setHomeAmountHiddenByDefault(hidden: Boolean) {
        context.userDataStore.edit { prefs ->
            prefs[homeAmountHiddenByDefaultKey] = hidden
        }
    }

    suspend fun setAssetAmountHiddenByDefault(hidden: Boolean) {
        context.userDataStore.edit { prefs ->
            prefs[assetAmountHiddenByDefaultKey] = hidden
        }
    }

    suspend fun clear() {
        context.userDataStore.edit { prefs ->
            val lastKnownUsername = prefs[usernameKey] ?: prefs[lastUsernameKey]
            val knownUids = prefs[knownUidsKey].orEmpty()
            val homeAmountHiddenByDefault = prefs[homeAmountHiddenByDefaultKey] ?: false
            val assetAmountHiddenByDefault = prefs[assetAmountHiddenByDefaultKey] ?: false
            prefs.clear()
            lastKnownUsername?.let { prefs[lastUsernameKey] = it }
            if (knownUids.isNotEmpty()) {
                prefs[knownUidsKey] = knownUids
            }
            prefs[homeAmountHiddenByDefaultKey] = homeAmountHiddenByDefault
            prefs[assetAmountHiddenByDefaultKey] = assetAmountHiddenByDefault
        }
    }

    private fun lastAckServerVersionKey(uid: String) = intPreferencesKey("last_ack_server_version_$uid")

    private fun lastPulledServerVersionKey(uid: String) = intPreferencesKey("last_pulled_server_version_$uid")

    private fun String?.trimmedUid(): String = this?.trim().orEmpty()

    companion object {
        /** 未登录时的本地账本 owner_uid，不参与服务器交互。 */
        const val LOCAL_UID = "__local__"
    }
}
