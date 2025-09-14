package com.phuonghai.jscattendanceapp.di

import android.content.Context
import com.phuonghai.jscattendanceapp.ml.EmbeddingUtils
import com.phuonghai.jscattendanceapp.ml.FaceAuthManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MlModule {

    @Provides
    @Singleton
    fun provideEmbeddingUtils(@ApplicationContext context: Context): EmbeddingUtils {
        return EmbeddingUtils(context)
    }

    @Provides
    @Singleton
    fun provideFaceAuthManager(embeddingUtils: EmbeddingUtils): FaceAuthManager {
        return FaceAuthManager(embeddingUtils)
    }
}
