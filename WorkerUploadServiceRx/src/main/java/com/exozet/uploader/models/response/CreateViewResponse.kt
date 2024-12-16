package com.exozet.uploader.models.response

import android.os.Parcelable
import com.exozet.uploader.models.Meta
import com.exozet.uploader.models.PublicUrls
import com.exozet.uploader.models.User
import kotlinx.parcelize.Parcelize

@Parcelize
data class CreateViewResponse(
    var context: String? = null,
    var id: String? = null,
    var type: String? = null,
    var adId: String? = null,
    var state: String? = null,
    var imageCollection: String? = null,
    var useFreeImageCollection: Boolean? = null,
    var mobileDeUser: User? = null,
    var createdAt: String? = null,
    var meta: Meta? = null,
    var publicUrls: PublicUrls? = null,
    var exportFileMediaUrl: String? = null,
    var thumbnailMediaUrl: String? = null
) : Parcelable