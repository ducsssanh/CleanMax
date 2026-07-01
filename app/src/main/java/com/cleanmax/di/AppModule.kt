package com.cleanmax.di

import android.content.Context
import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.db.CleanMaxDatabase
import com.cleanmax.core.scanner.FileGateway
import com.cleanmax.core.scanner.FileScanner
import com.cleanmax.core.scanner.StandardFileGateway
import com.cleanmax.core.settings.SettingsRepository
import com.cleanmax.core.settings.StorageAccessRepository
import com.cleanmax.feature.analyzer.StorageAnalyzer
import com.cleanmax.feature.cleaner.CorpseFinder
import com.cleanmax.feature.cleaner.SystemCleaner
import com.cleanmax.feature.duplicate.DuplicateFinder
import com.cleanmax.feature.scheduler.SchedulerRepository
import com.cleanmax.feature.squeezer.ImageSqueezer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CleanMaxDatabase =
        CleanMaxDatabase.getInstance(context)

    @Provides
    fun provideOperationLogger(database: CleanMaxDatabase): OperationLogger =
        OperationLogger(database.operationLogDao())

    @Provides
    fun provideFileScanner(): FileScanner = FileScanner()

    @Provides
    fun provideFileGateway(): FileGateway = StandardFileGateway()

    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository =
        SettingsRepository(context)

    @Provides
    @Singleton
    fun provideStorageAccessRepository(
        @ApplicationContext context: Context,
        settingsRepository: SettingsRepository
    ): StorageAccessRepository = StorageAccessRepository(context, settingsRepository)

    @Provides
    fun provideStorageAnalyzer(
        fileScanner: FileScanner,
        fileGateway: FileGateway,
        operationLogger: OperationLogger
    ): StorageAnalyzer = StorageAnalyzer(fileScanner, fileGateway, operationLogger)

    @Provides
    fun provideSystemCleaner(
        database: CleanMaxDatabase,
        fileGateway: FileGateway,
        operationLogger: OperationLogger
    ): SystemCleaner = SystemCleaner(database.cleanupRuleDao(), fileGateway, operationLogger)

    @Provides
    fun provideCorpseFinder(
        @ApplicationContext context: Context,
        database: CleanMaxDatabase,
        operationLogger: OperationLogger
    ): CorpseFinder = CorpseFinder(context, database.clutterRuleDao(), operationLogger)

    @Provides
    fun provideDuplicateFinder(fileGateway: FileGateway, operationLogger: OperationLogger): DuplicateFinder =
        DuplicateFinder(fileGateway, operationLogger)

    @Provides
    fun provideImageSqueezer(
        @ApplicationContext context: Context,
        operationLogger: OperationLogger
    ): ImageSqueezer = ImageSqueezer(context, operationLogger)

    @Provides
    @Singleton
    fun provideSchedulerRepository(
        @ApplicationContext context: Context,
        database: CleanMaxDatabase
    ): SchedulerRepository = SchedulerRepository(context, database.scheduleConfigDao())
}
