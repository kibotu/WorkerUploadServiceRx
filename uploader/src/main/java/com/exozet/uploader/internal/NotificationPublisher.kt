package com.exozet.uploader.internal

import android.app.NotificationManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.core.app.NotificationCompat
import com.exozet.android.core.extensions.resString
import com.exozet.android.core.services.notifications.PushNotificationPublisher
import com.exozet.uploader.R

internal class NotificationPublisher(val context: Context) {

    private val notificationManager by lazy { context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager }

    fun createUploadNotification(fileName: String, id: Int) {
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_file_upload_black_24dp)
            .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher))
            .setContentTitle(context.getString(R.string.notification_upload_progress, fileName))
            .setProgress(100, 1, true)
            .setOngoing(true)
            .build()

        PushNotificationPublisher

        with(notificationManager) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val mChannel = android.app.NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    R.string.app_name.resString,
                    NotificationManager.IMPORTANCE_HIGH
                )
                createNotificationChannel(mChannel)
            }
            // Issue the notification.
            notify(id, notification)
        }
    }

    fun createStatusNotification(message: String, fileName: String, id: Int) {
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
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

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "NOTIFICATION_CHANNEL_ID"
    }
}