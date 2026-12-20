package academy.rayan.app

import academy.rayan.app.data.Prefs
import academy.rayan.app.data.Video
import academy.rayan.app.data.YouTubeRepository
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = Prefs(app)
    private var pendingVideoId: String? = null

    var videos by mutableStateOf(prefs.loadCache())
        private set
    var loading by mutableStateOf(false)
        private set
    var failed by mutableStateOf(false)
        private set
    var query by mutableStateOf("")
    var selected by mutableStateOf<Video?>(null)
    var notificationsEnabled by mutableStateOf(prefs.notificationsEnabled)
        private set

    init {
        refresh()
    }

    fun refresh() {
        if (loading) return
        viewModelScope.launch {
            loading = true
            try {
                val list = YouTubeRepository.fetchVideos()
                videos = list
                failed = false
                prefs.saveCache(list)
                // ویدیوهایی که کاربر در برنامه دیده، دیگر اعلان نمی‌شوند.
                prefs.seenIds = prefs.seenIds + list.map { it.id }
                resolvePending()
            } catch (e: Exception) {
                failed = true
            } finally {
                loading = false
            }
        }
    }

    /** باز کردن ویدیو از روی اعلان. */
    fun open(videoId: String) {
        val v = videos.firstOrNull { it.id == videoId }
        if (v != null) {
            selected = v
        } else {
            pendingVideoId = videoId
            refresh()
        }
    }

    private fun resolvePending() {
        val id = pendingVideoId ?: return
        pendingVideoId = null
        videos.firstOrNull { it.id == id }?.let { selected = it }
    }

    fun setNotifications(enabled: Boolean) {
        notificationsEnabled = enabled
        prefs.notificationsEnabled = enabled
    }
}
