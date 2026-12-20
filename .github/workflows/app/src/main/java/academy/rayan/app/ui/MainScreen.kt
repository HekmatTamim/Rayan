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

/** نوار پایین به سبک Taskbar ویندوز ۱۱: شناور، شیشه‌ای و با نشانگر کوچک زیر آیتم فعال. */
@Composable
private fun GlassTaskbar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.glass(RoundedCornerShape(30.dp), strong = true).padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        tabs.forEachIndexed { index, t ->
            val active = index == selected
            Column(
                Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (active) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.14f) else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(index) }
                    .padding(horizontal = 22.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(t.icon, null, tint = if (active) Accent else InkSoft, modifier = Modifier.size(24.dp))
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(t.titleRes),
                    color = if (active) Ink else InkSoft,
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                )
                Spacer(Modifier.height(3.dp))
                Box(
                    Modifier
                        .width(if (active) 16.dp else 5.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (active) Accent else androidx.compose.ui.graphics.Color.Transparent),
                )
            }
        }
    }
}
