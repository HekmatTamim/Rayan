package academy.rayan.app.data

import org.json.JSONArray
import org.json.JSONObject

data class Video(
    val id: String,
    val title: String,
    val published: Long,
    val thumbnail: String,
    val description: String,
    val views: Long,
) {
    val watchUrl: String get() = "https://www.youtube.com/watch?v=$id"

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("published", published)
        .put("thumbnail", thumbnail)
        .put("description", description)
        .put("views", views)

    companion object {
        fun fromJson(o: JSONObject) = Video(
            id = o.getString("id"),
            title = o.optString("title"),
            published = o.optLong("published"),
            thumbnail = o.optString("thumbnail"),
            description = o.optString("description"),
            views = o.optLong("views"),
        )

        fun listToJson(list: List<Video>): String {
            val arr = JSONArray()
            list.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun listFromJson(json: String?): List<Video> {
            if (json.isNullOrBlank()) return emptyList()
            return try {
                val arr = JSONArray(json)
                (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}
