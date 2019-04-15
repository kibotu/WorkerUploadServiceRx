package com.exozet.uploader.models.request

import org.parceler.Parcel

@Parcel(Parcel.Serialization.BEAN)
data class CreateLogoViewRequest(
    var logo: String? = null
)