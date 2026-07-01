package com.cleanmax.di

import com.cleanmax.core.devtools.DemoDataSeeder
import com.cleanmax.feature.devtools.FileDemoDataSeeder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DevToolsModule {
    @Provides
    @Singleton
    fun provideDemoDataSeeder(): DemoDataSeeder = FileDemoDataSeeder()
}
