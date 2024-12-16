package com.exozet.uploader.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Media(
    var context: String? = null,
    var id: String? = null,
    var type: String? = null,
    var idM: String? = null,
    var publicUrls: PublicUrls? = null
) : Parcelable