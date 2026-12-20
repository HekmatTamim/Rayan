package academy.rayan.app.work

import academy.rayan.app.MainActivity
import academy.rayan.app.R
import academy.rayan.app.data.Video
import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.net.URL

object Notifications {
    const val CHANNEL_ID = "new_videos"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notif_channel_desc)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun hasPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    /** باید روی نخ پس‌زمینه صدا زده شود (تصویر بندانگشتی را دانلود می‌کند). */
    @SuppressLint("MissingPermission")
    fun notifyNewVideo(context: Context, video: Video, title: String? = null) {
        if (!hasPermission(context)) return
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_VIDEO_ID, video.id)
        }
        val pending = PendingIntent.getActivity(
            context,
            video.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val bitmap = loadBitmap(video.thumbnail)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_play)
            .setColor(0xFF1E9BFF.toInt())
            .setContentTitle(title ?: context.getString(R.string.notif_new_video))
            .setContentText(video.title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(pending)

        if (bitmap != null) {
            builder.setLargeIcon(bitmap)
            builder.setStyle(
                NotificationCompat.BigPictureStyle()
                    .bigPicture(bitmap)
                    .setSummaryText(video.title),
            )
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(video.title))
        }
        nm.notify(video.id.hashCode(), builder.build())
    }

    private fun loadBitmap(url: String): Bitmap? {
        if (url.isBlank()) return null
        return try {
            URL(url).openStream().use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
    }
}
