package academy.rayan.app.ui.components

import academy.rayan.app.ui.theme.Accent
import academy.rayan.app.ui.theme.AccentDeep
import academy.rayan.app.ui.theme.BgBase
import academy.rayan.app.ui.theme.Ink
import academy.rayan.app.ui.theme.Violet
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** پس‌زمینه‌ی زنده با لکه‌های نوری، شبیه کاغذدیواری ویندوز ۱۱ (Mica/Bloom). */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier, animate: Boolean = true) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val t = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "t",
    )
    Box(
        modifier
            .fillMaxSize()
            .background(BgBase)
            .drawBehind {
                val w = size.width
                val h = size.height
                val p = if (animate) t.value else 0.5f
                fun blob(color: Color, alpha: Float, cx: Float, cy: Float, r: Float) {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = r,
                        ),
                    )
                }
                blob(Color(0xFF3347D9), 0.45f, w * (0.05f + 0.12f * p), h * (0.05f + 0.05f * p), w * 1.1f)
                blob(Color(0xFF7A5CFF), 0.26f, w * (0.98f - 0.12f * p), h * (0.38f + 0.05f * p), w * 0.9f)
                blob(Color(0xFF0FB5A5), 0.20f, w * (0.10f + 0.10f * p), h * (0.78f - 0.05f * p), w * 0.9f)
                blob(Color(0xFFFF6B9A), 0.10f, w * (0.92f - 0.08f * p), h * 0.97f, w * 0.7f)
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0x66070A12))))
            },
    )
}

private val GlassFill = Brush.verticalGradient(
    listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.045f)),
)
private val GlassFillStrong = Brush.verticalGradient(
    listOf(Color.White.copy(alpha = 0.17f), Color.White.copy(alpha = 0.08f)),
)
private val GlassBorder = Brush.linearGradient(
    listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.04f), Color.White.copy(alpha = 0.12f)),
)

/** سطح شیشه‌ای: پرکننده‌ی نیمه‌شفاف + حاشیه‌ی نوری مثل Acrylic ویندوز ۱۱. */
fun Modifier.glass(shape: Shape = RoundedCornerShape(20.dp), strong: Boolean = false): Modifier =
    this
        .clip(shape)
        .background(if (strong) GlassFillStrong else GlassFill)
        .border(BorderStroke(1.dp, GlassBorder), shape)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val base = modifier.glass(shape)
    Box(if (onClick != null) base.clickable(onClick = onClick) else base) {
        content()
    }
}

@Composable
fun GlassButton(
    text: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
) {
    val shape = RoundedCornerShape(14.dp)
    val bg = if (primary) {
        Modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Accent, AccentDeep)))
            .border(1.dp, Color.White.copy(alpha = 0.45f), shape)
    } else {
        Modifier.glass(shape, strong = true)
    }
    Row(
        modifier
            .then(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (primary) Color(0xFF00212F) else Ink, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            color = if (primary) Color(0xFF00212F) else Ink,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
        )
    }
}

@Composable
fun AccentBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Accent)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text, color = Color(0xFF00121C), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

/** دکمه‌ی دایره‌ای شیشه‌ای (برای پخش، بازگشت و …). */
@Composable
fun GlassCircleButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 44.dp,
    contentDescription: String? = null,
) {
    Box(
        modifier
            .size(size)
            .glass(CircleShape, strong = true)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Ink, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = modifier.fillMaxWidth())
}

val ScreenPadding = PaddingValues(horizontal = 16.dp)
