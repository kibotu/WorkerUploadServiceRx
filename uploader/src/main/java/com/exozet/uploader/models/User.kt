package com.exozet.uploader.models

import com.exozet.uploader.models.Media
import org.parceler.Parcel

@Parcel(Parcel.Serialization.BEAN)
data class User(
    var customerId: String? = null,
    var freeImage: Boolean? = null,
    var logo: Media? = null
)