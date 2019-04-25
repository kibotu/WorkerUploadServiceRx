package com.exozet.uploader.internal

import android.content.Context
import androidx.work.Data
import androidx.work.RxWorker
import androidx.work.WorkerParameters
import com.exozet.android.core.extensions.resString
import com.exozet.android.core.provider.GsonProvider.gson
import com.exozet.uploader.R
import com.exozet.uploader.models.Media
import com.exozet.uploader.models.User
import com.exozet.uploader.models.response.CreateViewResponse
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import me.jessyan.progressmanager.ProgressManager
import net.kibotu.ContextHelper
import java.io.File

/**
 * Uploads Media object to a server using the [UploadApi].
 */
internal class UploadWorker(
    context: Context,
    workerParameters: WorkerParameters
) : RxWorker(context, workerParameters) {

    private val filePath = inputData.getString(MediaObjectOperations.ARG_FILE_PATH) ?: ""

    private val adsId = inputData.getString(MediaObjectOperations.ARG_ADS_ID) ?: ""

    private val logoFlag = inputData.getBoolean(MediaObjectOperations.ARG_LOGO_FLAG, false)

    private val imageType = MediaObjectType.INTERNAL_IMAGE.name

    private val fileName = filePath.substring(filePath.lastIndexOf("/") + 1)

    private val mediaType: String = inputData.getString(MediaObjectOperations.ARG_MEDIA_TYPE) ?: imageType

    private val notifyUploadId = if (mediaType == imageType) NOTIFICATION_UPLOAD_IMAGE_ID else NOTIFICATION_UPLOAD_VIDEO_ID

    private val notifyStatusId = if (mediaType == imageType) NOTIFICATION_STATUS_IMAGE_ID else NOTIFICATION_STATUS_VIDEO_ID

    private val notificationPublisher = NotificationPublisher(ContextHelper.getApplication()!!)

    override fun createWork(): Single<Result> {
        val file = File(filePath)

        val uploadInternalImage = UploadService.uploadInternalImage(file)
        val uploadExternalVideo = UploadService.uploadExternalVideo(file)
        val uploadMediaObject = if (mediaType == imageType) uploadInternalImage else uploadExternalVideo

        return uploadMediaObject
            .doOnSubscribe { notificationPublisher.createUploadNotification(fileName, notifyUploadId) }
            .doAfterSuccess {
                notificationPublisher.cancel(notifyUploadId)
                notificationPublisher.createStatusNotification(R.string.notification_upload_success.resString, fileName, notifyStatusId)
            }
            .doOnError {
                notificationPublisher.cancel(notifyUploadId)
                notificationPublisher.createStatusNotification(it.localizedMessage, fileName, notifyStatusId)
                Result.failure(
                    Data.Builder()
                        .putString(UPLOAD_AD_ID, adsId)
                        .putBoolean(UPLOAD_WAS_IMAGE, mediaType == imageType)
                        .putBoolean(UPLOAD_LOGO, logoFlag)
                        .build()
                )
            }
            .flatMap {

                val request = if (logoFlag) {
                    createLogoForThisUser(it)
                } else
                    createView(it)

                request
            }
            .map {
                Result.success(Data.Builder().putString(UPLOAD_MEDIA_OBJECTS_RESULT, gson.toJson(it)).build())
            }
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
    }

    private fun createView(it: Media): Single<CreateViewResponse> {
        return if (mediaType == imageType)
            UploadService.createInternalView(adId = adsId, sourceMedia = it.id!!)
        else
            UploadService.createExternalView(adId = adsId, sourceMedia = it.id!!)
    }

    private fun createLogoForThisUser(it: Media): Single<User> = UploadService.createLogoView(it.id!!)

    companion object {
        private const val NOTIFICATION_UPLOAD_IMAGE_ID = 1_1
        private const val NOTIFICATION_UPLOAD_VIDEO_ID = 1_2
        private const val NOTIFICATION_STATUS_IMAGE_ID = 2_1
        private const val NOTIFICATION_STATUS_VIDEO_ID = 2_2
        const val UPLOAD_MEDIA_OBJECTS_RESULT = "UPLOAD_MEDIA_OBJECTS_RESULT"
        const val UPLOAD_AD_ID = "UPLOAD_AD_ID"
        const val UPLOAD_WAS_IMAGE = "UPLOAD_WAS_IMAGE"
        const val UPLOAD_LOGO = "UPLOAD_LOGO"
    }
}