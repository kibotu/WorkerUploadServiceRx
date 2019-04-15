package com.exozet.uploader

import android.content.Context
import net.kibotu.logger.Logger
import java.io.File
import java.io.IOException

fun Context.copyAssetFileToCache(fileName: String): File? {
    return try {
        File(this.cacheDir, fileName).apply {
            outputStream().use { cache -> assets.open(fileName).use { it.copyTo(cache) } }
        }
    } catch (e: IOException) {
        Logger.e(e)
        null
    }
}