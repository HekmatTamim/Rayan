package academy.rayan.app.data

import academy.rayan.app.Config
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.time.OffsetDateTime

/** ویدیوهای کانال را از فید رسمی RSS یوتیوب می‌خواند (بدون نیاز به کلید API). */
object YouTubeRepository {

    suspend fun fetchVideos(): List<Video> = withContext(Dispatchers.IO) {
        val conn = URL(Config.FEED_URL).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 15_000
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) RayanAcademyApp/1.0")
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${conn.responseCode}")
            }
            conn.inputStream.use { parse(it) }
        } finally {
            conn.disconnect()
        }
    }

    private fun parse(stream: InputStream): List<Video> {
        val parser = Xml.newPullParser()
        parser.setInput(stream, "UTF-8")

        val out = mutableListOf<Video>()
        var inEntry = false
        var id = ""
        var title = ""
        var published = 0L
        var thumb = ""
        var desc = ""
        var views = 0L

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                val name = parser.name
                if (name == "entry") {
                    inEntry = true
                    id = ""; title = ""; published = 0L; thumb = ""; desc = ""; views = 0L
                } else if (inEntry) {
                    when (name) {
                        "yt:videoId" -> id = parser.nextText().trim()
                        "title" -> title = parser.nextText().trim()
                        "published" -> published = parseDate(parser.nextText().trim())
                        "media:thumbnail" -> thumb = parser.getAttributeValue(null, "url") ?: ""
                        "media:description" -> desc = parser.nextText().trim()
                        "media:statistics" ->
                            views = parser.getAttributeValue(null, "views")?.toLongOrNull() ?: 0L
                    }
                }
            } else if (event == XmlPullParser.END_TAG && parser.name == "entry") {
                if (id.isNotEmpty()) {
                    val thumbnail = thumb.ifEmpty { "https://i.ytimg.com/vi/$id/hqdefault.jpg" }
                    out.add(Video(id, title, published, thumbnail, desc, views))
                }
                inEntry = false
            }
            event = parser.next()
        }
        return out.sortedByDescending { it.published }
    }

    private fun parseDate(s: String): Long =
        try {
            OffsetDateTime.parse(s).toInstant().toEpochMilli()
        } catch (e: Exception) {
            0L
        }
}
