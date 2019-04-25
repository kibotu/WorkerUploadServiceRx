package com.exozet.uploader.demo

import com.exozet.android.core.extensions.resBoolean
import com.exozet.android.core.extensions.resLong
import com.exozet.android.core.extensions.resString
import com.exozet.android.core.extensions.toJsonPrettyPrinting
import com.exozet.android.core.services.network.interceptors.*
import com.exozet.uploader.UploadApi
import me.jessyan.progressmanager.ProgressManager
import net.kibotu.logger.Logger.logv
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


class NetworkModule(val authorizationInterceptor: AuthorizationInterceptor) {

    companion object {

        var environment = R.string.environment_preview.resString // R.string.environment_live.resString

        val uploadBaseUrl: String
            get() = when (environment) {
                R.string.environment_live.resString -> R.string.upload_base_url_live
                R.string.environment_preview.resString -> R.string.upload_base_url_preview
                else -> R.string.inventory_base_url_preview
            }.resString
    }

    private fun createOkHttpClient(): OkHttpClient.Builder = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .readTimeout(R.integer.readTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .writeTimeout(R.integer.writeTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .connectTimeout(R.integer.connectTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .addInterceptor(UrlDecodedInterceptor())
        .addInterceptor(ContentTypeInterceptor())
        .addInterceptor(authorizationInterceptor)
        .addInterceptor(createHttpLoggingInterceptor { R.bool.enable_http_logging.resBoolean })
        .addInterceptor(createOKLogInterceptor())
        .addInterceptor(LoadingInterceptor { logv(it.toJsonPrettyPrinting()) })
        .addCertificates(/*"certificate.pem"*/ dangerouslyTrustingAllHosts = R.bool.dangerously_trusting_all_hosts.resBoolean)

    private inline fun <reified T> createWebService(okHttpClient: OkHttpClient, url: String): T = Retrofit.Builder()
        .baseUrl(url)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
        .build()
        .create(T::class.java)

    fun createUploadService() = createWebService<UploadApi>(ProgressManager.getInstance().with(createOkHttpClient()).build(), uploadBaseUrl)
}