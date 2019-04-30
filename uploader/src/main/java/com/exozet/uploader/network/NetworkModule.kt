package com.exozet.uploader.network

import com.exozet.android.core.extensions.resBoolean
import com.exozet.android.core.extensions.resLong
import com.exozet.android.core.extensions.toJsonPrettyPrinting
import com.exozet.android.core.services.network.interceptors.*
import com.exozet.android.core.storage.secureStorage
import com.exozet.android.core.storage.sharedPreference
import com.exozet.uploader.R
import com.exozet.uploader.UploadApi
import me.jessyan.progressmanager.ProgressManager
import net.kibotu.logger.Logger.logv
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


class NetworkModule {

    companion object {
        const val UPLOAD_BASE_URL_KEY = "upload_base_url"
    }

    private var accessToken by secureStorage("access_token", "")

    private var baseUrl by sharedPreference(UPLOAD_BASE_URL_KEY, "")

    private fun createOkHttpClient(): OkHttpClient.Builder = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .readTimeout(R.integer.readTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .writeTimeout(R.integer.writeTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .connectTimeout(R.integer.connectTimeoutInSeconds.resLong, TimeUnit.SECONDS)
        .addInterceptor(UrlDecodedInterceptor())
        .addInterceptor(ContentTypeInterceptor())
        .addInterceptor(AuthorizationInterceptor { accessToken })
        .addInterceptor(createHttpLoggingInterceptor { R.bool.enable_http_logging.resBoolean })
        .addInterceptor(LoadingInterceptor { logv(it.toJsonPrettyPrinting()) })
        .addCertificates(/*"certificate.pem"*/ dangerouslyTrustingAllHosts = R.bool.dangerously_trusting_all_hosts.resBoolean)

    private inline fun <reified T> createWebService(okHttpClient: OkHttpClient, url: String): T = Retrofit.Builder()
        .baseUrl(url)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
        .build()
        .create(T::class.java)

    fun createUploadService() = createWebService<UploadApi>(ProgressManager.getInstance().with(createOkHttpClient()).build(), baseUrl)
}