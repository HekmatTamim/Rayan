package academy.rayan.app.data

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("rayan_prefs", Context.MODE_PRIVATE)

    var notificationsEnabled: Boolean
        get() = sp.getBoolean("notifications", true)
        set(value) = sp.edit().putBoolean("notifications", value).apply()

    /** شناسه‌ی ویدیوهایی که قبلاً دیده یا اعلان شده‌اند. */
    var seenIds: Set<String>
        get() = HashSet(sp.getStringSet("seen_ids", emptySet()) ?: emptySet())
        set(value) = sp.edit().putStringSet("seen_ids", HashSet(value)).apply()

    fun saveCache(videos: List<Video>) {
        sp.edit().putString("cache", Video.listToJson(videos)).apply()
    }

    fun loadCache(): List<Video> = Video.listFromJson(sp.getString("cache", null))
}
