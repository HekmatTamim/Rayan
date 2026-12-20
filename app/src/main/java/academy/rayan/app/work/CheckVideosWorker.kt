package academy.rayan.app.work

import academy.rayan.app.data.Prefs
import academy.rayan.app.data.YouTubeRepository
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/** هر ۱۵ دقیقه فید کانال را بررسی می‌کند و برای ویدیوهای تازه اعلان می‌فرستد. */
class CheckVideosWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = Prefs(applicationContext)
        return try {
            val videos = YouTubeRepository.fetchVideos()
            prefs.saveCache(videos)

            val seen = prefs.seenIds
            val ids = videos.map { it.id }.toSet()
            if (seen.isEmpty()) {
                // اولین اجرا: فقط وضعیت فعلی را ثبت می‌کنیم تا اعلان قدیمی نیاید.
                prefs.seenIds = ids
                return Result.success()
            }

            val fresh = videos.filter { it.id !in seen }
            if (fresh.isNotEmpty()) {
                prefs.seenIds = seen + ids
                if (prefs.notificationsEnabled) {
                    fresh.sortedBy { it.published }.takeLast(3).forEach {
                        Notifications.notifyNewVideo(applicationContext, it)
                    }
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
