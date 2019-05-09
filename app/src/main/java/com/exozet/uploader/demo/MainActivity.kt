package com.exozet.uploader.demo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.work.WorkManager
import com.exozet.android.core.extensions.onClick
import com.exozet.android.core.storage.secureStorage
import com.exozet.android.core.storage.sharedPreference
import com.exozet.uploader.copyAssetFileToCache
import com.exozet.uploader.internal.MediaObjectOperations
import com.exozet.uploader.network.NetworkModule
import kotlinx.android.synthetic.main.activity_main.*
import net.kibotu.logger.LogcatLogger
import net.kibotu.logger.Logger
import net.kibotu.logger.Logger.logv

class MainActivity : AppCompatActivity() {

    private var accessToken by secureStorage("access_token", "")

    private var baseUrl by sharedPreference(NetworkModule.UPLOAD_BASE_URL_KEY, "")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Logger.addLogger(LogcatLogger())

        accessToken = "6320447e-3e22-4d4c-b29a-89216cd82e4f"
        baseUrl = "http://mobile.de.stage1.prod.exozet.com" // http://mobile.de.stage1.prod.exozet.com/api/media_objects

        WorkManager.getInstance().pruneWork()

        upload_image.onClick {
            logv("uploadImage")
            uploadImage("183675255", "car.png")
        }

        upload_video.onClick {
            //            uploadVideo("265106349", "1556182710212_183675255.mp4")
            uploadVideo("183675255", "test.mp4")
        }

        upload_multiple_images.onClick {
            uploadMultipleImages()
        }

        LocalBroadcastManager.getInstance(this)
                .registerReceiver(broadcastReceiver, intentFilter())
    }

    override fun onPause() {
        super.onPause()
        LocalBroadcastManager.getInstance(this)
                .unregisterReceiver(broadcastReceiver)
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

    val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            logv(intent?.getStringExtra(MediaObjectOperations.UPLOAD_MEDIA_VIEW))
        }
    }

    private fun intentFilter(): IntentFilter {
        val intentFilter = IntentFilter()
        intentFilter.addAction(MediaObjectOperations::class.java.simpleName)
        return intentFilter
    }
}