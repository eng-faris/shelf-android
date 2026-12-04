package com.example.shelfandroid.di

import android.content.Context
import com.example.shelfandroid.data.backup.BackupFiles
import com.example.shelfandroid.data.backup.BackupScheduler
import com.example.shelfandroid.data.backup.WorkManagerBackupScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BackupModule {

    @Provides
    @Singleton
    fun provideBackupFiles(@ApplicationContext context: Context): BackupFiles =
        BackupFiles(directory = File(context.filesDir, "backups"))
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BackupBindingModule {

    @Binds
    @Singleton
    abstract fun bindBackupScheduler(impl: WorkManagerBackupScheduler): BackupScheduler
}
