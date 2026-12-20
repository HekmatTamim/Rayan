package academy.rayan.app

/** تنظیمات کانال یوتیوب. فقط همین فایل را برای کانال دیگر تغییر دهید. */
object Config {
    const val CHANNEL_ID = "UC_Ot2w39884PEWpkoCJqiPw"
    const val CHANNEL_URL = "https://www.youtube.com/@rayan.academy2026"
    const val SUBSCRIBE_URL = "$CHANNEL_URL?sub_confirmation=1"
    const val FEED_URL = "https://www.youtube.com/feeds/videos.xml?channel_id=$CHANNEL_ID"
    const val CHECK_INTERVAL_MINUTES = 15L
}
