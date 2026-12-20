package academy.rayan.app.ui.screens

import academy.rayan.app.MainViewModel
import academy.rayan.app.R
import academy.rayan.app.data.Video
import academy.rayan.app.ui.components.AccentBadge
import academy.rayan.app.ui.components.GlassButton
import academy.rayan.app.ui.components.GlassCard
import academy.rayan.app.ui.components.SectionTitle
import academy.rayan.app.ui.components.glass
import academy.rayan.app.ui.theme.Accent
import academy.rayan.app.ui.theme.AccentDeep
import academy.rayan.app.ui.theme.Ink
import academy.rayan.app.ui.theme.InkFaint
import academy.rayan.app.ui.theme.InkSoft
import academy.rayan.app.ui.theme.Violet
import academy.rayan.app.ui.timeAgoFa
import academy.rayan.app.ui.viewsFa
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: MainViewModel, onOpenSettings: () -> Unit) {
    val q = vm.query.trim()
    val filtered = remember(vm.videos, q) {
        if (q.isEmpty()) vm.videos else vm.videos.filter { it.title.contains(q, ignoreCase = true) }
    }
    val showHero = q.isEmpty() && filtered.isNotEmpty()
    val list = if (showHero) filtered.drop(1) else filtered
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    PullToRefreshBox(
        isRefreshing = vm.loading,
        onRefresh = { vm.refresh() },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top + 12.dp, bottom = bottom + 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { Header(onBell = onOpenSettings) }
            item { SearchBox(vm.query, onChange = { vm.query = it }) }

            if (vm.failed && vm.videos.isEmpty()) {
                item { ErrorCard(onRetry = { vm.refresh() }) }
            } else if (vm.failed) {
                item { OfflineBanner() }
            }

            if (showHero) {
                item { HeroCard(filtered.first(), onClick = { vm.selected = filtered.first() }) }
            }

            if (list.isNotEmpty()) {
                item {
                    SectionTitle(
                        stringResource(if (q.isEmpty()) R.string.latest_videos else R.string.all_results),
                        Modifier.padding(top = 6.dp),
                    )
                }
                items(list, key = { it.id }) { v ->
                    VideoRow(v, onClick = { vm.selected = v })
                }
            } else if (!vm.failed && !vm.loading && q.isNotEmpty()) {
                item {
                    Text(
                        stringResource(R.string.empty_results),
                        color = InkSoft,
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(onBell: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF3A2BA8), AccentDeep)))
                .glass(RoundedCornerShape(14.dp), strong = true),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.greeting), color = InkSoft, fontSize = 12.sp)
            Text(
                stringResource(R.string.channel_title),
                color = Ink,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            Modifier
                .size(44.dp)
                .glass(CircleShape, strong = true)
                .clip(CircleShape)
                .clickable(onClick = onBell),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.NotificationsActive, null, tint = Accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun SearchBox(value: String, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    Row(
        Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, null, tint = InkSoft, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(stringResource(R.string.search_hint), color = InkFaint, fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(color = Ink, fontSize = 14.sp, fontFamily = academy.rayan.app.ui.theme.Vazirmatn),
                cursorBrush = SolidColor(Accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            Icon(
                Icons.Rounded.Close, null, tint = InkSoft,
                modifier = Modifier.size(20.dp).clickable { onChange("") },
            )
        }
    }
}

@Composable
private fun HeroCard(video: Video, onClick: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), onClick = onClick) {
        Column {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                AsyncImage(
                    model = video.thumbnail,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000)))),
                )
                AccentBadge(stringResource(R.string.badge_new), Modifier.align(Alignment.TopStart).padding(12.dp))
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(62.dp)
                        .glass(CircleShape, strong = true),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
            }
            Column(Modifier.padding(16.dp)) {
                Text(
                    video.title,
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    lineHeight = 26.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                MetaLine(video)
            }
        }
    }
}

@Composable
private fun VideoRow(video: Video, onClick: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(132.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                AsyncImage(
                    model = video.thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(26.dp)
                        .glass(CircleShape, strong = true),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    video.title,
                    color = Ink,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                MetaLine(video)
            }
        }
    }
}

@Composable
private fun MetaLine(video: Video) {
    val parts = buildList {
        val ago = timeAgoFa(video.published)
        if (ago.isNotEmpty()) add(ago)
        if (video.views > 0) add(viewsFa(video.views) + " " + stringResource(R.string.views_suffix))
    }
    Text(parts.joinToString("  •  "), color = InkSoft, fontSize = 12.sp)
}

@Composable
private fun ErrorCard(onRetry: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Rounded.WifiOff, null, tint = Violet, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.error_load),
                color = Ink,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 24.sp,
            )
            Spacer(Modifier.height(14.dp))
            GlassButton(stringResource(R.string.retry), Icons.Rounded.Refresh, onRetry, primary = true)
        }
    }
}

@Composable
private fun OfflineBanner() {
    Row(
        Modifier.fillMaxWidth().glass(RoundedCornerShape(14.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.WifiOff, null, tint = Accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(stringResource(R.string.offline_banner), color = InkSoft, fontSize = 12.sp, lineHeight = 20.sp)
    }
}
