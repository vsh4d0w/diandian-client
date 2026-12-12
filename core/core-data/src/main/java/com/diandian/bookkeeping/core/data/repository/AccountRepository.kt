package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.model.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun getAllAccounts(): Flow<List<Account>>
    fun getComputedBalance(accountId: Long): Flow<Long>
    suspend fun getAccountById(id: Long): Account?
    suspend fun insertAccount(account: Account): Long
    suspend fun updateAccount(account: Account)
    suspend fun deleteAccount(account: Account)
    suspend fun initDefaultAccounts()
    suspend fun getMaxSortOrder(): Int
}
