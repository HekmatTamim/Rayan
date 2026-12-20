package academy.rayan.app.ui.screens

import academy.rayan.app.BuildConfig
import academy.rayan.app.MainViewModel
import academy.rayan.app.R
import academy.rayan.app.data.Video
import academy.rayan.app.ui.components.GlassButton
import academy.rayan.app.ui.components.GlassCard
import academy.rayan.app.ui.components.glass
import academy.rayan.app.ui.theme.Accent
import academy.rayan.app.ui.theme.AccentDeep
import academy.rayan.app.ui.theme.Ink
import academy.rayan.app.ui.theme.InkFaint
import academy.rayan.app.ui.theme.InkSoft
import academy.rayan.app.work.Notifications
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var permissionGranted by remember { mutableStateOf(Notifications.hasPermission(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted = it
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = top + 16.dp, bottom = bottom + 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            stringResource(R.string.tab_settings),
            color = Ink,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
        )

        GlassCard(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Notifications, null, tint = Accent, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_notifications), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.settings_notifications_desc), color = InkSoft, fontSize = 12.sp, lineHeight = 20.sp)
                }
                Spacer(Modifier.width(10.dp))
                Switch(
                    checked = vm.notificationsEnabled,
                    onCheckedChange = { vm.setNotifications(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF00212F),
                        checkedTrackColor = Accent,
                        uncheckedThumbColor = InkSoft,
                        uncheckedTrackColor = Color.White.copy(alpha = 0.12f),
                        uncheckedBorderColor = Color.White.copy(alpha = 0.35f),
                    ),
                )
            }
        }

        if (!permissionGranted && Build.VERSION.SDK_INT >= 33) {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.settings_permission), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.settings_permission_desc), color = InkSoft, fontSize = 12.sp, lineHeight = 20.sp)
                    Spacer(Modifier.height(12.dp))
                    GlassButton(
                        stringResource(R.string.grant),
                        null,
                        onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        primary = true,
                    )
                }
            }
        }

        GlassButton(
            stringResource(R.string.settings_test),
            Icons.Rounded.Send,
            onClick = {
                scope.launch {
                    val sample = vm.videos.firstOrNull()
                        ?: Video("", context.getString(R.string.channel_title), 0L, "", "", 0L)
                    withContext(Dispatchers.IO) {
                        Notifications.notifyNewVideo(context, sample, context.getString(R.string.notif_test_title))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(16.dp)).padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(Icons.Rounded.Schedule, null, tint = AccentDeep, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(stringResource(R.string.settings_check_interval), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.settings_battery), color = InkSoft, fontSize = 12.sp, lineHeight = 20.sp)
            }
        }

        Text(
            stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
            color = InkFaint,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
    }
}
