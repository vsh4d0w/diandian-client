package com.diandian.bookkeeping.core.data.auth

import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.network.auth.TokenProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenProviderImpl @Inject constructor(
    private val userPreferences: UserPreferences,
) : TokenProvider {
    override fun getToken(): String? {
        return userPreferences.getTokenSync()
    }
}
