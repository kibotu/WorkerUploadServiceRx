package com.exozet.uploader.models.request

import android.os.Parcelable
import com.exozet.uploader.models.Meta
import kotlinx.parcelize.Parcelize

@Parcelize
data class CreateViewRequest(
    var adId: String? = null,
    var meta: Meta? = Meta("value"),
    var imageMedia: String? = null,
    var useFreeImageCollection: Boolean? = null,
    var thumbnail: String? = null,
    var sourceMedia: String? = null
) : Parcelable