package com.exozet.uploader

import com.exozet.uploader.models.Media
import com.exozet.uploader.models.User
import com.exozet.uploader.models.request.CreateLogoViewRequest
import com.exozet.uploader.models.request.CreateViewRequest
import com.exozet.uploader.models.response.CreateViewResponse
import io.reactivex.Single
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*


interface UploadApi {

    @Headers("Authorization: Bearer")
    @Multipart
    @Streaming
    @POST("api/media_objects")
    fun uploadExternalVideo(
        @Part("providerName") providerName: RequestBody,
        @Part binaryContent: MultipartBody.Part
    ): Single<Media>

    @Headers("Authorization: Bearer")
    @Multipart
    @Streaming
    @POST("api/media_objects")
    fun uploadInternalImage(
        @Part("providerName") providerName: RequestBody,
        @Part binaryContent: MultipartBody.Part
    ): Single<Media>

    @Headers("Authorization: Bearer")
    @POST("/api/internal_views")
    fun createInternalView(@Body data: CreateViewRequest): Single<CreateViewResponse>

    @Headers("Authorization: Bearer")
    @POST("/api/v2/external_views")
    fun createExternalView(@Body data: CreateViewRequest): Single<CreateViewResponse>

    @Headers("Authorization: Bearer")
    @PUT("/api/users/me")
    fun createLogoView(@Body data: CreateLogoViewRequest): Single<User>
}