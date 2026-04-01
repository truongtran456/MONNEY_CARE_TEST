package com.example.monney_care.di

import com.example.monney_care.data.repository.CategoryRepositoryImpl
import com.example.monney_care.data.repository.TransactionRepositoryImpl
import com.example.monney_care.domain.repository.CategoryRepository
import com.example.monney_care.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository
    
    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl
    ): CategoryRepository
}
