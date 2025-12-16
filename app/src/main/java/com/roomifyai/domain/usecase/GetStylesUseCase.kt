package com.roomifyai.domain.usecase

import com.roomifyai.domain.model.StyleTag
import com.roomifyai.domain.repository.ImageGenerationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetStylesUseCase @Inject constructor(
    private val repository: ImageGenerationRepository
) {
    operator fun invoke(): Flow<Result<List<StyleTag>>> = repository.getStyleTags()
}





