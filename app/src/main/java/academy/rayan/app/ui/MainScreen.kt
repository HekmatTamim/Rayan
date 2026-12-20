package academy.rayan.app.ui

import academy.rayan.app.MainViewModel
import academy.rayan.app.R
import academy.rayan.app.ui.components.AuroraBackground
import academy.rayan.app.ui.components.glass
import academy.rayan.app.ui.screens.ChannelScreen
import academy.rayan.app.ui.screens.HomeScreen
import academy.rayan.app.ui.screens.PlayerScreen
import academy.rayan.app.ui.screens.SettingsScreen
import academy.rayan.app.ui.theme.Accent
import academy.rayan.app.ui.theme.Ink
import academy.rayan.app.ui.theme.InkSoft
import academy.rayan.app.work.Notifications
import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.mutableStateOf

private data class Tab(val titleRes: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(R.string.tab_home, Icons.Rounded.Home),
    Tab(R.string.tab_channel, Icons.Rounded.Subscriptions),
    Tab(R.string.tab_settings, Icons.Rounded.Settings),
)

@Composable
fun MainScreen(vm: MainViewModel) {
    val context = LocalContext.current
    var tab by rememberSaveable { mutableIntStateOf(0) }

    // درخواست اجازه‌ی اعلان (اندروید ۱۳+)
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && !Notifications.hasPermission(context)) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val video = vm.selected
    BackHandler(enabled = video == null && tab != 0) { tab = 0 }

    Box(Modifier.fillMaxSize()) {
        AuroraBackground(animate = video == null)

        Crossfade(targetState = tab, label = "tabs") { current ->
            when (current) {
                0 -> HomeScreen(vm, onOpenSettings = { tab = 2 })
                1 -> ChannelScreen(vm)
                else -> SettingsScreen(vm)
            }
        }

        GlassTaskbar(
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp),
        )

        if (video != null) {
            PlayerScreen(video = video, onClose = { vm.selected = null })
        }
    }
}

/** نوار پایین شناور به سبک Taskbar ویندوز ۱۱: آیتم فعال با برچسب و رنگ تأکید باز می‌شود. */
@Composable
private fun GlassTaskbar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.glass(RoundedCornerShape(32.dp), strong = true).padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, t ->
            val active = index == selected
            Row(
                Modifier
                    .animateContentSize()
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (active) Accent.copy(alpha = 0.20f) else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(index) }
                    .padding(horizontal = if (active) 18.dp else 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(t.icon, null, tint = if (active) Accent else InkSoft, modifier = Modifier.size(22.dp))
                if (active) {
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(t.titleRes), color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
