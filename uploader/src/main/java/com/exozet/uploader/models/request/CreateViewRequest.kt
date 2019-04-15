package com.exozet.uploader.models.request

import com.exozet.uploader.models.Meta
import org.parceler.Parcel

@Parcel(Parcel.Serialization.BEAN)
data class CreateViewRequest(
    var adId: String? = null,
    var meta: Meta? = Meta("value"),
    var imageMedia: String? = null,
    var useFreeImageCollection: Boolean? = null,
    var thumbnail: String? = null,
    var sourceMedia: String? = null
)