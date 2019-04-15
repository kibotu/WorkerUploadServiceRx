package com.exozet.uploader
/**
 * Builds and holds WorkContinuation based on supplied filters.
 */
internal class MediaObjectOperations private constructor(val continuation: WorkContinuation) {

    companion object {
        const val ARG_ADS_ID = "ARG_ADS_ID"
        const val ARG_FILE_PATH = "ARG_FILE_PATH"
        const val ARG_MEDIA_TYPE = "ARG_MEDIA_TYPE"
        const val ARG_LOGO_FLAG = "ARG_LOGO_FLAG"
        const val TAG_OUTPUT = "OUTPUT"
    }

    internal class Builder {

        private val files = arrayListOf<Pair<String, MediaObjectType>>()

        private var adsId = ""

        private var isUploadingLogo = false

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
            isUploadingLogo = true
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
                    UploadWorker.UPLOAD_MEDIA_OBJECTS_WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    OneTimeWorkRequest.from(CheckConnectionStatusWorker::class.java)
                )

            val constraints = Constraints.Builder().apply {
                setRequiresBatteryNotLow(true)
                setRequiredNetworkType(NetworkType.CONNECTED)
                setRequiresCharging(false)
                setRequiresStorageNotLow(true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) setRequiresDeviceIdle(true)
            }.build()

            files.forEach { pair ->
                val upload = OneTimeWorkRequestBuilder<UploadWorker>()
                    .setInputData(createInputData(pair))
                    .setConstraints(constraints)
                    .addTag(TAG_OUTPUT)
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
            ARG_LOGO_FLAG to isUploadingLogo
        )
    }
}