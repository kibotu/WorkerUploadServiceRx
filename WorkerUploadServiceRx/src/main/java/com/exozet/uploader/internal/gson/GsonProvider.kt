package com.exozet.uploader.internal.gson


import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken

/**
 * Created by [Jan Rabe](https://about.me/janrabe).
 */

val iso8601Format = "yyyy-MM-dd'T'HH:mm:ssZZZZZ"


val gsonWithDate by lazy {
    with(GsonExclusionStrategy()) {
        GsonBuilder()
            .addSerializationExclusionStrategy(this)
            .addDeserializationExclusionStrategy(this)
            .disableHtmlEscaping()
            .setDateFormat(iso8601Format)
            .create()
    }
}

val gson by lazy {
    with(GsonExclusionStrategy()) {
        GsonBuilder()
            .addSerializationExclusionStrategy(this)
            .addDeserializationExclusionStrategy(this)
            .disableHtmlEscaping()
            .create()
    }
}

val gsonPrettyPrinting by lazy {
    with(GsonExclusionStrategy()) {
        GsonBuilder()
            .addSerializationExclusionStrategy(this)
            .addDeserializationExclusionStrategy(this)
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create()
    }
}

inline fun <reified T> T.toJson(): String = gson.toJson(this)

inline fun <reified T> T.toJsonPrettyPrinting(): String = gsonPrettyPrinting.toJson(this)

inline fun <reified T> String.fromJson(): T = gson.fromJson(this)

inline fun <reified T> Gson.fromJson(json: String): T =
    this.fromJson<T>(json, object : TypeToken<T>() {}.type)