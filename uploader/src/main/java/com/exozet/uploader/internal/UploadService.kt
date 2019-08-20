package com.exozet.uploader.internal

import com.exozet.uploader.UploadApi
import com.exozet.uploader.models.Media
import com.exozet.uploader.models.request.CreateLogoViewRequest
import com.exozet.uploader.models.request.CreateViewRequest
import io.reactivex.Single
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File

class UploadService(var uploadApi: UploadApi) {

    fun uploadExternalVideo(video: File): Single<Media> {
        val binaryContent = prepareFilePart(video, "video/mp4")
        val providerName = RequestBody.create(
            "text/plain".toMediaTypeOrNull(),
            "Application\\Sonata\\MediaBundle\\Provider\\VideoProvider"
        )
        return uploadApi.uploadExternalVideo(providerName, binaryContent)
    }

    fun uploadInternalImage(image: File): Single<Media> {
        val binaryContent = prepareFilePart(image, "image/jpeg")
        val providerName =
            RequestBody.create("text/plain".toMediaTypeOrNull(), "sonata.media.provider.image")

        return uploadApi.uploadInternalImage(providerName, binaryContent)
    }

    fun createExternalView(adId: String, sourceMedia: String, useBackgroundFree: Boolean = false) =
        uploadApi.createExternalView(
            CreateViewRequest(
                adId = adId,
                useFreeImageCollection = useBackgroundFree,
                sourceMedia = "/api/media/$sourceMedia"
            )
        )

    fun createInternalView(adId: String, sourceMedia: String) =
        uploadApi.createInternalView(
            CreateViewRequest(
                adId = adId,
                imageMedia = "/api/media/$sourceMedia",
                thumbnail = "/api/media/$sourceMedia"
            )
        )

    fun createLogoView(sourceMedia: String) =
        uploadApi.createLogoView(
            CreateLogoViewRequest(
                logo = "/api/media/$sourceMedia"
            )
        )

    // region multipart helper

    private fun prepareFilePart(file: File, mediaType: String): MultipartBody.Part {
        // create RequestBody instance from file
        return MultipartBody.Part.createFormData(
            "binaryContent",
            file.name,
            RequestBody.create(mediaType.toMediaTypeOrNull(), file)
        )
    }
}