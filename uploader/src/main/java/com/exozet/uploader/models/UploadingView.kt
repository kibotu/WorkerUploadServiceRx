package com.exozet.uploader.models

import org.parceler.Parcel

@Parcel(Parcel.Serialization.BEAN)
data class UploadingView(
        var adId: String? = null,
        var progress: Int? = null,
        var isImage: Boolean = false
)