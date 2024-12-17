package com.exozet.uploader.network

import com.exozet.uploader.R
import com.exozet.uploader.UploadApi
import com.exozet.uploader.internal.gson.gson
import com.exozet.uploader.internal.gson.toJsonPrettyPrinting
import com.exozet.uploader.internal.network.AuthorizationInterceptor
import com.exozet.uploader.internal.network.ContentTypeInterceptor
import com.exozet.uploader.internal.network.LoadingInterceptor
import com.exozet.uploader.internal.network.createHttpLoggingInterceptor
import com.exozet.uploader.internal.storage.sharedPreference
import me.jessyan.progressmanager.ProgressManager
import net.kibotu.resourceextension.resBoolean
import net.kibotu.resourceextension.resLong
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit


class NetworkModule {

    companion object {
        const val UPLOAD_BASE_URL_KEY = "upload_base_url"
    }

    private var accessToken by sharedPreference("access_token", "")

    private var baseUrl by sharedPreference(UPLOAD_BASE_URL_KEY, "")

    private fun createOkHttpClient(): OkHttpClient.Builder = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .readTimeout(R.integer.readTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .writeTimeout(R.integer.writeTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .connectTimeout(R.integer.connectTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .addInterceptor(ContentTypeInterceptor())
        .addInterceptor(AuthorizationInterceptor { accessToken })
        .addInterceptor(createHttpLoggingInterceptor { R.bool.enable_http_logging.resBoolean })
        .addInterceptor(LoadingInterceptor { Timber.v(it.toJsonPrettyPrinting()) })

    private inline fun <reified T> createWebService(okHttpClient: OkHttpClient, url: String): T =
        Retrofit.Builder()
            .baseUrl(url)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
            .build()
            .create(T::class.java)

    fun createUploadService() = createWebService<UploadApi>(
        ProgressManager.getInstance().with(createOkHttpClient()).build(), baseUrl
    )
}