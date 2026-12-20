package academy.rayan.app.ui.screens

import academy.rayan.app.R
import academy.rayan.app.data.Video
import academy.rayan.app.ui.components.AuroraBackground
import academy.rayan.app.ui.components.GlassButton
import academy.rayan.app.ui.components.GlassCard
import academy.rayan.app.ui.components.GlassCircleButton
import academy.rayan.app.ui.components.glass
import academy.rayan.app.ui.theme.Accent
import academy.rayan.app.ui.theme.Ink
import academy.rayan.app.ui.theme.InkSoft
import academy.rayan.app.ui.timeAgoFa
import academy.rayan.app.ui.viewsFa
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AColor
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** مدیریت تمام‌صفحه‌ی پخش‌کننده‌ی یوتیوب داخل WebView. */
private class FullscreenChrome(private val activity: Activity?) : WebChromeClient() {
    private var customView: View? = null
    private var callback: CustomViewCallback? = null

    val isFullscreen: Boolean get() = customView != null

    override fun onShowCustomView(view: View, cb: CustomViewCallback) {
        val act = activity
        if (act == null || customView != null) {
            cb.onCustomViewHidden()
            return
        }
        customView = view
        callback = cb
        view.setBackgroundColor(AColor.BLACK)
        (act.window.decorView as ViewGroup).addView(
            view,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
        )
        act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        WindowCompat.getInsetsController(act.window, act.window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onHideCustomView() {
        val act = activity
        val view = customView ?: return
        if (act != null) {
            (act.window.decorView as ViewGroup).removeView(view)
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            WindowCompat.getInsetsController(act.window, act.window.decorView)
                .show(WindowInsetsCompat.Type.systemBars())
        }
        customView = null
        callback?.onCustomViewHidden()
        callback = null
    }
}

@Composable
fun PlayerScreen(video: Video, onClose: () -> Unit) {
    val context = LocalContext.current
    val chrome = remember { FullscreenChrome(context.findActivity()) }
    var expanded by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { chrome.onHideCustomView() } }
    BackHandler {
        if (chrome.isFullscreen) chrome.onHideCustomView() else onClose()
    }

    Box(Modifier.fillMaxSize()) {
        AuroraBackground(animate = false)
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlassCircleButton(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    onClick = onClose,
                    contentDescription = stringResource(R.string.back),
                )
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.now_playing), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(22.dp), strong = true)
                    .padding(5.dp),
            ) {
                YouTubePlayer(
                    videoId = video.id,
                    chrome = chrome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(18.dp)),
                )
            }

            Column {
                Text(video.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 28.sp)
                Spacer(Modifier.height(6.dp))
                val meta = buildList {
                    val ago = timeAgoFa(video.published)
                    if (ago.isNotEmpty()) add(ago)
                    if (video.views > 0) add(viewsFa(video.views) + " " + stringResource(R.string.views_suffix))
                }
                Text(meta.joinToString("  •  "), color = InkSoft, fontSize = 12.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassButton(
                    stringResource(R.string.open_in_youtube),
                    Icons.Rounded.OpenInNew,
                    onClick = { openUrl(context, video.watchUrl) },
                    modifier = Modifier.weight(1.4f),
                    primary = true,
                )
                GlassButton(
                    stringResource(R.string.share),
                    Icons.Rounded.Share,
                    onClick = {
                        val text = context.getString(R.string.share_text, video.title, video.watchUrl)
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(send, null))
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            if (video.description.isNotBlank()) {
                GlassCard(Modifier.fillMaxWidth(), onClick = { expanded = !expanded }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.description), color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            video.description,
                            color = InkSoft,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            maxLines = if (expanded) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(if (expanded) R.string.show_less else R.string.show_more),
                            color = Accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubePlayer(videoId: String, chrome: WebChromeClient, modifier: Modifier) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val holder = remember { arrayOfNulls<WebView>(1) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> holder[0]?.onPause()
                Lifecycle.Event.ON_RESUME -> holder[0]?.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            holder[0]?.let {
                it.stopLoading()
                it.loadUrl("about:blank")
                it.destroy()
            }
            holder[0] = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).also { web ->
                holder[0] = web
                web.setBackgroundColor(AColor.BLACK)
                web.settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    loadWithOverviewMode = true
                    useWideViewPort = true
                }
                web.webChromeClient = chrome
                web.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        if (request.isForMainFrame) {
                            openUrl(view.context, request.url.toString())
                            return true
                        }
                        return false
                    }
                }
                val html = """
                    <!DOCTYPE html><html><head>
                    <meta name="viewport" content="width=device-width,initial-scale=1">
                    <style>html,body{margin:0;height:100%;background:#000;overflow:hidden}
                    iframe{position:absolute;top:0;left:0;width:100%;height:100%;border:0}</style>
                    </head><body>
                    <iframe src="https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0&modestbranding=1&fs=1"
                      allow="autoplay; encrypted-media; picture-in-picture; fullscreen" allowfullscreen></iframe>
                    </body></html>
                """.trimIndent()
                web.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
            }
        },
    )
}
