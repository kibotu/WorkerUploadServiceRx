package com.exozet.uploader.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Meta(
    var key: String? = null
) : Parcelable