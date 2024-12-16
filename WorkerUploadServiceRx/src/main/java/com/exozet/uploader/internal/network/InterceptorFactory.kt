package com.exozet.uploader.internal.network

import okhttp3.logging.HttpLoggingInterceptor
import timber.log.Timber

fun createHttpLoggingInterceptor(enableLogging: () -> Boolean): HttpLoggingInterceptor =
    HttpLoggingInterceptor(object : HttpLoggingInterceptor.Logger {
        override fun log(message: String) {
            Timber.v(message)
        }
    }).apply {
        level = if (enableLogging())
            HttpLoggingInterceptor.Level.BODY
        else
            HttpLoggingInterceptor.Level.NONE
    }
