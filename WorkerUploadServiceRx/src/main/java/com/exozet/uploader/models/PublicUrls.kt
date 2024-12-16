package com.exozet.uploader.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PublicUrls(
    var exterior_view_2160: String? = null,
    var interior_view_2160: String? = null,
    var exterior_view_1080: String? = null,
    var interior_view_1080: String? = null,
    var exterior_view_720: String? = null,
    var interior_view_720: String? = null,
    var exterior_view_480: String? = null,
    var interior_view_480: String? = null,
    var reference: String? = null
) : Parcelable