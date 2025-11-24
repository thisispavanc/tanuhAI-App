package com.tanuh.phq9.di

import android.content.Context
import androidx.room.Room
import com.tanuh.phq9.data.local.AppDatabase
import com.tanuh.phq9.data.local.SubmissionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "phq9_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideSubmissionDao(appDatabase: AppDatabase): SubmissionDao {
        return appDatabase.submissionDao()
    }
}
