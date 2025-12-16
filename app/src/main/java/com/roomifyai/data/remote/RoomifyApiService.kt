package com.roomifyai.data.remote

import com.roomifyai.data.remote.dto.GenerateImagesResponseDto
import com.roomifyai.data.remote.dto.StyleTagDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface RoomifyApiService {

    @GET("api/v1/styles")
    suspend fun getStyles(): List<StyleTagDto>

    @Multipart
    @POST("api/v1/generate")
    suspend fun generateImages(
        @Part image: MultipartBody.Part,
        @Part("style") style: RequestBody,
        @Part("model") model: RequestBody
    ): GenerateImagesResponseDto
}

