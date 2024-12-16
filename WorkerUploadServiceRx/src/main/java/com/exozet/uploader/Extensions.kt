package com.exozet.uploader

import android.content.Context
import timber.log.Timber
import java.io.File
import java.io.IOException

fun Context.copyAssetFileToCache(fileName: String): File? = try {
    File(cacheDir, fileName).apply {
        outputStream().use { cache -> assets.open(fileName).use { it.copyTo(cache) } }
    }
} catch (e: IOException) {
    Timber.e(e)
    null
}