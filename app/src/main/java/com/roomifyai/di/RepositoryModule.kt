package com.roomifyai.di

import com.roomifyai.data.repository.ImageGenerationRepositoryImpl
import com.roomifyai.domain.repository.ImageGenerationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindImageGenerationRepository(
        impl: ImageGenerationRepositoryImpl
    ): ImageGenerationRepository
}





