package com.exozet.uploader.demo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.exozet.uploader.Uploader
import kotlinx.android.synthetic.main.activity_main.*

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        upload_image.setOnClickListener {
            val fileName = "mountains.jpg"
            val mediaObjectOperations = MediaObjectOperations.Builder()
                    .addFile(context.getCachedFilePath(fileName), MediaObjectType.INTERNAL_IMAGE)
                    .setAdsId("")
                    .build()
            mediaObjectOperations.continuation.enqueue()
        }
        upload_video.setOnClickListener {
            //todo : don't put large files into the project - update filename if want to test
            val fileName = ""
            val mediaObjectOperations = MediaObjectOperations.Builder()
                    .addFile(this.context!!.getCachedFilePath(fileName), MediaObjectType.INTERNAL_IMAGE)
                    .setAdsId("")
                    .build()
            mediaObjectOperations.continuation.enqueue()
        }
    }
}