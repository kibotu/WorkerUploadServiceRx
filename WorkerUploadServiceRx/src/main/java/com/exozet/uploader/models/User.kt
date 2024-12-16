package com.exozet.uploader.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    var customerId: String? = null,
    var freeImage: Boolean? = null,
    var logo: Media? = null
) : Parcelable