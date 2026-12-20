package academy.rayan.app.ui.screens

import academy.rayan.app.Config
import academy.rayan.app.MainViewModel
import academy.rayan.app.R
import academy.rayan.app.ui.components.GlassButton
import academy.rayan.app.ui.components.GlassCard
import academy.rayan.app.ui.components.glass
import academy.rayan.app.ui.fa
import academy.rayan.app.ui.theme.AccentDeep
import academy.rayan.app.ui.theme.Accent
import academy.rayan.app.ui.theme.Ink
import academy.rayan.app.ui.theme.InkSoft
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun openLink(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
    }
}

@Composable
fun ChannelScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = top + 16.dp, bottom = bottom + 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        GlassCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp)) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF3A2BA8), AccentDeep)))
                        .glass(RoundedCornerShape(28.dp), strong = true),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(60.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.channel_title),
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text("@rayan.academy2026", color = Accent, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Text(
                    stringResource(R.string.channel_about),
                    color = InkSoft,
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Stat(Icons.Rounded.OndemandVideo, vm.videos.size.fa(), "ویدیوی اخیر")
                }
            }
        }

        GlassButton(
            stringResource(R.string.subscribe),
            Icons.Rounded.Subscriptions,
            onClick = { openLink(context, Config.SUBSCRIBE_URL) },
            modifier = Modifier.fillMaxWidth(),
            primary = true,
        )
        GlassButton(
            stringResource(R.string.visit_channel),
            Icons.Rounded.OndemandVideo,
            onClick = { openLink(context, Config.CHANNEL_URL) },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(16.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.NotificationsActive, null, tint = Accent, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.channel_hint), color = InkSoft, fontSize = 13.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun Stat(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String) {
    Row(
        Modifier.glass(RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.width(6.dp))
        Text(label, color = InkSoft, fontSize = 12.sp)
    }
}
