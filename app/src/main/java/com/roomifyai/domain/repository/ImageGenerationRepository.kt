package com.roomifyai.domain.repository

import android.net.Uri
import com.roomifyai.domain.model.GeneratedImage
import com.roomifyai.domain.model.StyleTag
import kotlinx.coroutines.flow.Flow

interface ImageGenerationRepository {
    fun getStyleTags(): Flow<Result<List<StyleTag>>>
    fun generateImages(
        imageUri: Uri,
        styleIds: List<String>
    ): Flow<Result<List<GeneratedImage>>>
}




