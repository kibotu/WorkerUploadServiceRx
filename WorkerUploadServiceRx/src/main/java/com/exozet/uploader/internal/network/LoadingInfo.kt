package com.exozet.uploader.internal.network

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class LoadingInfo(
    val name: String = "",
    val isLoading: Boolean = true,
    val time: Long = System.currentTimeMillis()
) : Parcelable