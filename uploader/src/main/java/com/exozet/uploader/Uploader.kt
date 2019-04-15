package com.exozet.uploader

import com.exozet.uploader.internal.UploadService

class Uploader(uploadApi: UploadApi) {

    init {
        UploadService.uploadApi = uploadApi
    }
}