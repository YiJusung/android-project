package com.roomifyai.data.repository

import android.net.Uri
import android.util.Log
import com.roomifyai.data.remote.RoomifyApiService
import com.roomifyai.data.remote.dto.toDomain
import com.roomifyai.data.util.UriHelper
import com.roomifyai.domain.model.GeneratedImage
import com.roomifyai.domain.model.StyleTag
import com.roomifyai.domain.repository.ImageGenerationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class ImageGenerationRepositoryImpl @Inject constructor(
    private val apiService: RoomifyApiService,
    private val uriHelper: UriHelper
) : ImageGenerationRepository {

    override fun getStyleTags(): Flow<Result<List<StyleTag>>> = flow {
        val response = apiService.getStyles()
        Log.d("ImageGeneration", "스타일 태그 응답 받음: ${response.size}개")
        val domainTags = response.toDomain()
        Log.d("ImageGeneration", "도메인 모델 변환 완료: ${domainTags.size}개")
        emit(Result.success(domainTags))
    }.catch { throwable ->
        Log.e("ImageGeneration", "스타일 태그 로딩 실패", throwable)
        emit(Result.failure(throwable))
    }

    override fun generateImages(
        imageUri: Uri,
        styleIds: List<String>
    ): Flow<Result<List<GeneratedImage>>> = flow {
        val imagePart = uriHelper.toImagePart(imageUri)
        val styleValue = styleIds.joinToString(", ")
        val stylePart = uriHelper.toTextPart(styleValue)
        val modelPart = uriHelper.toTextPart("gemini-2.0-flash-lite")
        val response = apiService.generateImages(
            image = imagePart,
            style = stylePart,
            model = modelPart
        )
        val domainImages = response.toDomain()
        Log.d("ImageGeneration", "이미지 생성 성공: ${domainImages.size}개")
        domainImages.forEachIndexed { index, image ->
            Log.d("ImageGeneration", "이미지 $index: URL 길이=${image.url.length}, 시작=${image.url.take(50)}...")
        }
        emit(Result.success(domainImages))
    }.catch { throwable ->
        val errorMessage = when (throwable) {
            is HttpException -> {
                when (throwable.code()) {
                    400 -> "요청이 잘못되었습니다. 서버에서 처리할 수 없습니다."
                    500 -> "서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요."
                    503 -> "서버가 일시적으로 사용할 수 없습니다. 잠시 후 다시 시도해주세요."
                    else -> "서버 오류 (${throwable.code()}): ${throwable.message()}"
                }
            }
            is SocketTimeoutException -> "요청 시간이 초과되었습니다. 네트워크 연결을 확인해주세요."
            is IOException -> "네트워크 연결 오류가 발생했습니다. 인터넷 연결을 확인해주세요."
            else -> throwable.message ?: "알 수 없는 오류가 발생했습니다."
        }
        emit(Result.failure(Exception(errorMessage, throwable)))
    }
}

