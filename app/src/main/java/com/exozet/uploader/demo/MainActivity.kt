package com.exozet.uploader.demo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.work.WorkManager
import com.exozet.uploader.copyAssetFileToCache
import com.exozet.uploader.demo.databinding.ActivityMainBinding
import com.exozet.uploader.internal.MediaObjectOperations
import com.exozet.uploader.network.NetworkModule
import sharedPreference
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var accessToken by sharedPreference("access_token", "")

    private var baseUrl by sharedPreference(NetworkModule.UPLOAD_BASE_URL_KEY, "")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        accessToken = "6320447e-3e22-4d4c-b29a-89216cd82e4f"
        baseUrl =
            "http://mobile.de.stage1.prod.exozet.com" // http://mobile.de.stage1.prod.exozet.com/api/media_objects

        binding.setup()
    }

    private fun ActivityMainBinding.setup() {
        WorkManager.getInstance(applicationContext).pruneWork()

        uploadImage.setOnClickListener {
            Timber.v("uploadImage")
            uploadImage("183675255", "car.png")
        }

        uploadVideo.setOnClickListener {
            //            uploadVideo("265106349", "1556182710212_183675255.mp4")
            uploadVideo("183675255", "test.mp4")
        }

        uploadMultipleImages.setOnClickListener {
            uploadMultipleImages()
        }

        LocalBroadcastManager.getInstance(this@MainActivity)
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
            Timber.v(intent?.getStringExtra(MediaObjectOperations.UPLOAD_MEDIA_VIEW))
        }
    }

    private fun intentFilter(): IntentFilter {
        val intentFilter = IntentFilter()
        intentFilter.addAction(MediaObjectOperations::class.java.simpleName)
        return intentFilter
    }
}