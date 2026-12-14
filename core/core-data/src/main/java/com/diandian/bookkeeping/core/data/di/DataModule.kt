package com.diandian.bookkeeping.core.data.di

import com.diandian.bookkeeping.core.data.auth.TokenProviderImpl
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.AccountRepositoryImpl
import com.diandian.bookkeeping.core.data.repository.AuthRepository
import com.diandian.bookkeeping.core.data.repository.AuthRepositoryImpl
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.BillRepositoryImpl
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.data.repository.EntityRepository
import com.diandian.bookkeeping.core.data.repository.EntityRepositoryImpl
import com.diandian.bookkeeping.core.data.repository.PopulationRepository
import com.diandian.bookkeeping.core.data.repository.PopulationRepositoryImpl
import com.diandian.bookkeeping.core.data.repository.CategoryRepositoryImpl
import com.diandian.bookkeeping.core.data.repository.LabelRepository
import com.diandian.bookkeeping.core.data.repository.LabelRepositoryImpl
import com.diandian.bookkeeping.core.data.repository.UpdateRepository
import com.diandian.bookkeeping.core.data.repository.UpdateRepositoryImpl
import com.diandian.bookkeeping.core.network.auth.TokenProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindBillRepository(impl: BillRepositoryImpl): BillRepository

    @Binds
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    abstract fun bindEntityRepository(impl: EntityRepositoryImpl): EntityRepository

    @Binds
    abstract fun bindPopulationRepository(impl: PopulationRepositoryImpl): PopulationRepository

    @Binds
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository

    @Binds
    abstract fun bindLabelRepository(impl: LabelRepositoryImpl): LabelRepository

    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindUpdateRepository(impl: UpdateRepositoryImpl): UpdateRepository

    @Binds
    abstract fun bindTokenProvider(impl: TokenProviderImpl): TokenProvider
}
