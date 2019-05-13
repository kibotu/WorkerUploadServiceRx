package com.exozet.uploader.models

import org.parceler.Parcel

@Parcel(Parcel.Serialization.BEAN)
data class UploadingInfo(
        var adId: String? = null,
        var progress: Int? = null,
        var isImage: Boolean = false
)