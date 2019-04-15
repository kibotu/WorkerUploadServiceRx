package com.exozet.uploader.models

import org.parceler.Parcel

@Parcel(Parcel.Serialization.BEAN)
data class Meta(
    var key: String? = null
)