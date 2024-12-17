package com.exozet.uploader.internal

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.work.Data
import androidx.work.RxWorker
import androidx.work.WorkerParameters
import com.exozet.uploader.R
import com.exozet.uploader.internal.gson.gson
import com.exozet.uploader.internal.storage.sharedPreference
import com.exozet.uploader.models.Media
import com.exozet.uploader.models.UploadingInfo
import com.exozet.uploader.models.User
import com.exozet.uploader.models.response.CreateViewResponse
import com.exozet.uploader.network.NetworkModule
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import me.jessyan.progressmanager.ProgressListener
import me.jessyan.progressmanager.ProgressManager
import me.jessyan.progressmanager.body.ProgressInfo
import net.kibotu.resourceextension.resString
import timber.log.Timber
import java.io.File

/**
 * Uploads Media object to a server using the [UploadApi].
 */
internal class UploadWorker(
    context: Context,
    workerParameters: WorkerParameters
) : RxWorker(context, workerParameters), ProgressListener {

    private val filePath = inputData.getString(MediaObjectOperations.ARG_FILE_PATH) ?: ""

    private val adsId = inputData.getString(MediaObjectOperations.ARG_ADS_ID) ?: ""

    private val logoFlag = inputData.getBoolean(MediaObjectOperations.ARG_LOGO_FLAG, false)

    private val backgroundFlag =
        inputData.getBoolean(MediaObjectOperations.ARG_BACKGROUND_FLAG, false)

    private val imageType = MediaObjectType.INTERNAL_IMAGE.name

    private val fileName = filePath.substring(filePath.lastIndexOf("/") + 1)

    private val mediaType: String = inputData.getString(MediaObjectOperations.ARG_MEDIA_TYPE)
        ?: imageType

    private val notifyUploadId =
        if (mediaType == imageType) NOTIFICATION_UPLOAD_IMAGE_ID else NOTIFICATION_UPLOAD_VIDEO_ID

    private val notifyStatusId =
        if (mediaType == imageType) NOTIFICATION_STATUS_IMAGE_ID else NOTIFICATION_STATUS_VIDEO_ID

    private val notificationPublisher = NotificationPublisher(applicationContext)

    private val uploadService by lazy { UploadService(NetworkModule().createUploadService()) }

    private val uuid = UIDGenerator.newUID()

    private var baseUrl by sharedPreference("upload_base_url", "")

    init {
        ProgressManager.getInstance().setRefreshTime(100)
    }

    override fun createWork(): Single<Result> {
        val file = File(filePath)

        val uploadUrl = "$baseUrl/api/media_objects"

        Timber.v("createWork for file=$filePath uploadUrl=$uploadUrl")

//        ProgressManager.getInstance().addRequestListener("http://mobile.de.stage1.prod.exozet.com/api/media_objects", this)
        ProgressManager.getInstance().addRequestListener(uploadUrl, this)

        val uploadInternalImage = uploadService.uploadInternalImage(file)
        val uploadExternalVideo = uploadService.uploadExternalVideo(file)
        val uploadMediaObject =
            if (mediaType == imageType) uploadInternalImage else uploadExternalVideo

        return uploadMediaObject
            .doOnSubscribe {
                Timber.v("$uuid doOnSubscribe")
                notificationPublisher.createUploadNotification(fileName, notifyUploadId)
            }
            .doAfterSuccess {
                Timber.v("$uuid doAfterSuccess $progress")
                ProgressManager.getInstance().removeRequestListener(this)
                notificationPublisher.cancel(notifyUploadId)
                notificationPublisher.createStatusNotification(
                    R.string.notification_upload_success.resString,
                    fileName,
                    notifyStatusId
                )
            }
            .doOnError {
                Timber.v("$uuid doOnError $progress")
                ProgressManager.getInstance().removeRequestListener(this)
                notificationPublisher.cancel(notifyUploadId)
                notificationPublisher.createStatusNotification(
                    it.localizedMessage.orEmpty(),
                    fileName,
                    notifyStatusId
                )
                Result.failure(
                    Data.Builder()
                        .putString(UPLOAD_AD_ID, adsId)
                        .putBoolean(UPLOAD_WAS_IMAGE, mediaType == imageType)
                        .putBoolean(UPLOAD_LOGO_FLAG, logoFlag)
                        .build()
                )
            }
            .flatMap {
                Timber.v("$uuid flatMap")

                val request = if (logoFlag) {
                    Timber.v("$uuid createLogoForThisUser")
                    createLogoForThisUser(it)
                } else {
                    Timber.v("$uuid createView")
                    createView(it)
                }

                request
            }
            .map {
                Timber.v("$uuid map")
                Result.success(
                    Data.Builder()
                        .putString(UPLOAD_MEDIA_OBJECTS_RESULT, gson.toJson(it))
                        .putBoolean(UPLOAD_LOGO_FLAG, logoFlag)
                        .build()
                )
            }
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
    }

    var progress: ProgressInfo? = null

    override fun onProgress(progressInfo: ProgressInfo?) {
//        Timber.v("$uuid onProgress percent=${progressInfo?.percent} speed=${progressInfo?.speed} $progressInfo")
        progress = progressInfo
//        notificationPublisher.createUploadNotification(fileName, notifyUploadId, progress?.percent)
        applicationContext.let {
            val uploadingView = UploadingInfo(adsId, progress?.percent, mediaType == imageType)
            val intent = Intent(MediaObjectOperations::class.java.simpleName)
                .putExtra(MediaObjectOperations.UPLOAD_MEDIA_VIEW, gson.toJson(uploadingView))
            LocalBroadcastManager.getInstance(it).sendBroadcast(intent)
        }
    }

    override fun onError(id: Long, e: java.lang.Exception?) {
        Timber.v("$uuid onError ${e?.localizedMessage}")
        e?.printStackTrace()
    }

    private fun createView(it: Media): Single<CreateViewResponse> = when (mediaType) {
        imageType -> uploadService.createInternalView(adId = adsId, sourceMedia = it.id!!)
        else -> uploadService.createExternalView(
            adId = adsId,
            sourceMedia = it.id!!,
            useBackgroundFree = backgroundFlag
        )
    }

    private fun createLogoForThisUser(it: Media): Single<User> =
        uploadService.createLogoView(it.id!!)

    companion object {
        private const val NOTIFICATION_UPLOAD_IMAGE_ID = 1_1
        private const val NOTIFICATION_UPLOAD_VIDEO_ID = 1_2
        private const val NOTIFICATION_STATUS_IMAGE_ID = 2_1
        private const val NOTIFICATION_STATUS_VIDEO_ID = 2_2
        const val UPLOAD_MEDIA_OBJECTS_RESULT = "UPLOAD_MEDIA_OBJECTS_RESULT"
        const val UPLOAD_AD_ID = "UPLOAD_AD_ID"
        const val UPLOAD_WAS_IMAGE = "UPLOAD_WAS_IMAGE"
        const val UPLOAD_LOGO_FLAG = "UPLOAD_LOGO_FLAG"
    }
}