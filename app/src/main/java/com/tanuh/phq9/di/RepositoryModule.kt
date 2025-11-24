package com.tanuh.phq9.di

import com.tanuh.phq9.data.repository.AuthRepositoryImpl
import com.tanuh.phq9.data.repository.SubmissionRepositoryImpl
import com.tanuh.phq9.domain.repository.AuthRepository
import com.tanuh.phq9.domain.repository.SubmissionRepository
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
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSubmissionRepository(
        submissionRepositoryImpl: SubmissionRepositoryImpl
    ): SubmissionRepository
}
