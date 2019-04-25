package com.exozet.uploader.demo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.exozet.android.core.extensions.onClick
import com.exozet.android.core.services.network.interceptors.AuthorizationInterceptor
import com.exozet.uploader.Uploader
import com.exozet.uploader.copyAssetFileToCache
import com.exozet.uploader.internal.MediaObjectOperations
import kotlinx.android.synthetic.main.activity_main.*
import net.kibotu.logger.LogcatLogger
import net.kibotu.logger.Logger

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Logger.addLogger(LogcatLogger())

        Uploader(NetworkModule(AuthorizationInterceptor { "6320447e-3e22-4d4c-b29a-89216cd82e4f" }).createUploadService())

        upload_image.onClick {
            uploadImage("183675255", "car.png")
        }

        upload_video.onClick {
            uploadVideo("265106349", "1556182710212_183675255.mp4")
            uploadVideo("265106385", "test.mp4")
        }

        upload_multiple_images.onClick {
            uploadMultipleImages()
        }
    }

    private fun uploadMultipleImages() {
        uploadImage("265106349", "car.png")
        uploadImage("265106385", "car.png")
        uploadImage("265106392", "car.png")
    }

    private fun uploadImage(adsId: String, fileName: String) {
        val mediaObjectOperations = MediaObjectOperations.Builder()
            .addImage(copyAssetFileToCache(fileName)!!.path)
            .setAdsId(adsId)
            .build()
        mediaObjectOperations.continuation.enqueue()
    }

    private fun uploadVideo(adsId: String, fileName: String) {
        val mediaObjectOperations = MediaObjectOperations.Builder()
            .addVideo(copyAssetFileToCache(fileName)!!.path)
            .setAdsId(adsId)
            .build()
        mediaObjectOperations.continuation.enqueue()
    }
}