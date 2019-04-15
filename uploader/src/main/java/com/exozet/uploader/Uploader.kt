package com.exozet.uploader

import com.exozet.uploader.internal.UploadService

class Uploader(private val uploadApi: UploadApi) {

    private val uploadService by lazy { UploadService(uploadApi) }


}