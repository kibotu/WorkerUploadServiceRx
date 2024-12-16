package com.exozet.uploader.internal

import android.app.NotificationManager
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.O
import androidx.annotation.IntRange
import androidx.core.app.NotificationCompat
import com.exozet.uploader.R
import net.kibotu.resourceextension.resName

internal class NotificationPublisher(private val context: Context) {

    private val notificationManager by lazy { context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager }

    fun createUploadNotification(
        fileName: String,
        id: Int,
        @IntRange(from = 0, to = 100) progress: Int? = null
    ) {
        val notification = NotificationCompat.Builder(context, context.packageName)
            .setSmallIcon(R.drawable.ic_file_upload_black_24dp)
            .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher))
            .setContentTitle(context.getString(R.string.notification_upload_progress, fileName))
            .setProgress(100, progress ?: 1, progress == null)
            .setOngoing(progress == null || progress < 100)
            .build()

        with(notificationManager) {
            if (SDK_INT >= O) {
                val channel = android.app.NotificationChannel(
                    context.packageName,
                    R.string.channel_human_readable_title.resName,
                    NotificationManager.IMPORTANCE_HIGH
                )
                createNotificationChannel(channel)
            }
            // Issue the notification.
            notify(id, notification)
        }
    }

    fun createStatusNotification(message: String, fileName: String, id: Int) {
        val notification = NotificationCompat.Builder(context, context.packageName)
            .setSmallIcon(R.drawable.ic_file_upload_black_24dp)
            .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher))
            .setContentTitle(context.getString(R.string.notification_upload_progress, fileName))
            .setContentText(message)
            .setOngoing(false)
            .build()


        // Issue the notification.
        notificationManager.notify(id, notification)
    }

    fun cancel(id: Int) = notificationManager.cancel(id)
}