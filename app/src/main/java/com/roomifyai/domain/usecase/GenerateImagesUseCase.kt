package com.roomifyai.domain.usecase

import android.net.Uri
import com.roomifyai.domain.model.GeneratedImage
import com.roomifyai.domain.repository.ImageGenerationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GenerateImagesUseCase @Inject constructor(
    private val repository: ImageGenerationRepository
) {
    operator fun invoke(imageUri: Uri, styleIds: List<String>): Flow<Result<List<GeneratedImage>>> =
        repository.generateImages(imageUri, styleIds)
}





