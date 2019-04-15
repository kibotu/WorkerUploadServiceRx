package com.exozet.uploader.models

import org.parceler.Parcel

@Parcel(Parcel.Serialization.BEAN)
data class Media(
    var context: String? = null,
    var id: String? = null,
    var type: String? = null,
    var idM: String? = null,
    var publicUrls: PublicUrls? = null
)