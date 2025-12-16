package com.roomifyai.di

import android.content.Context
import com.roomifyai.data.util.UriHelper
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
    fun provideUriHelper(@ApplicationContext context: Context): UriHelper = UriHelper(context)
}




