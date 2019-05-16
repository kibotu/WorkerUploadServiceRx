package com.exozet.uploader.internal

import android.os.Build
import androidx.work.*
import com.exozet.android.core.extensions.resString
import com.exozet.uploader.R
import com.exozet.uploader.WifiConnectWorker

/**
 * Builds and holds WorkContinuation based on supplied filters.
 */
class MediaObjectOperations private constructor(val continuation: WorkContinuation) {

    companion object {
        const val ARG_ADS_ID = "ARG_ADS_ID"
        const val ARG_FILE_PATH = "ARG_FILE_PATH"
        const val ARG_MEDIA_TYPE = "ARG_MEDIA_TYPE"
        const val ARG_LOGO_FLAG = "ARG_LOGO_FLAG"
        const val ARG_BACKGROUND_FLAG = "ARG_BACKGROUND_FLAG"
        const val UPLOAD_MEDIA_VIEW = "UPLOAD_MEDIA_VIEW"
        const val UPLOAD_LOGO = "UPLOAD_LOGO"
    }

    class Builder {

        private val files = arrayListOf<Pair<String, MediaObjectType>>()

        private var adsId = ""

        private var isUploadingLogo = false

        private var wantBackgroundFree = false

        //Use NOT_LOGO when uploading other staff.
        private var logoTAG = "NOT_LOGO"

        private var pushNotificationAppName: String = R.string.app_name.resString

        fun addFile(path: String?, objectType: MediaObjectType): Builder {
            if (path != null)
                files.add(Pair(path, objectType))
            return this
        }

        fun addImage(path: String?): Builder = addFile(path, MediaObjectType.INTERNAL_IMAGE)

        fun addVideo(path: String?): Builder = addFile(path, MediaObjectType.EXTERNAL_VIDEO)

        fun setAdsId(value: String): Builder {
            adsId = value
            return this
        }

        fun setLogoFlag(): Builder {
            logoTAG = UPLOAD_LOGO
            isUploadingLogo = true
            return this
        }

        fun setBackgroundFree(flag: Boolean): Builder {
            wantBackgroundFree = flag
            return this
        }

        /**
         * Creates the [WorkContinuation] depending on the list of selected filters.
         *
         * @return the instance of [WorkContinuation].
         */
        fun build(): MediaObjectOperations {
            var continuation = WorkManager.getInstance()
                    .beginUniqueWork(
                            "watch_wifi",
                            ExistingWorkPolicy.APPEND,
                            OneTimeWorkRequest.from(WifiConnectWorker::class.java)
                    )

            val constraints = Constraints.Builder().apply {
                setRequiresBatteryNotLow(false) // If want to switch it ON this constraint better to inform user.
                setRequiredNetworkType(NetworkType.CONNECTED) // Handle Wifi inside the app module.
                setRequiresCharging(false)
                setRequiresStorageNotLow(false) // I dont think we need that
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                    setRequiresDeviceIdle(false)
            }.build()

            files.forEach {
                val upload = OneTimeWorkRequestBuilder<UploadWorker>()
                        .setInputData(createInputData(it))
                        .setConstraints(constraints)
                        .addTag(adsId)
                        .addTag(it.first)
                        .addTag(logoTAG) // could be empty string
                        .addTag(MediaObjectOperations::class.java.simpleName)
                        .build()

                continuation = continuation.then(upload)
            }

            return MediaObjectOperations(continuation)
        }

        private fun createInputData(pair: Pair<String, MediaObjectType>): Data = workDataOf(
                ARG_FILE_PATH to pair.first,
                ARG_MEDIA_TYPE to pair.second.name,
                ARG_ADS_ID to adsId,
                ARG_LOGO_FLAG to isUploadingLogo,
                ARG_BACKGROUND_FLAG to wantBackgroundFree
        )
    }
}