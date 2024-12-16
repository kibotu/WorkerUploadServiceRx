package com.exozet.uploader.models.request

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CreateLogoViewRequest(
    var logo: String? = null
) : Parcelable