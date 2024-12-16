package com.exozet.uploader.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UploadingInfo(
    var adId: String? = null,
    var progress: Int? = null,
    var isImage: Boolean = false
) : Parcelable