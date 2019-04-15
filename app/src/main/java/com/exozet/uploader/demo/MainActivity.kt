package com.exozet.uploader.demo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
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

        val uploader = Uploader(NetworkModule().createUploadService())

        upload_image.setOnClickListener {
            val fileName = "mountains.jpg"

            val mediaObjectOperations = MediaObjectOperations.Builder()
                .addImage(copyAssetFileToCache(fileName)!!.path)
                .setAdsId("")
                .build()
            mediaObjectOperations.continuation.enqueue()
        }

        upload_video.setOnClickListener {
            val fileName = ""
            val mediaObjectOperations = MediaObjectOperations.Builder()
                .addVideo(copyAssetFileToCache(fileName)!!.path)
                .setAdsId("")
                .build()
            mediaObjectOperations.continuation.enqueue()
        }
    }
}