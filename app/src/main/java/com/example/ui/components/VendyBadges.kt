package com.example.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import kotlinx.coroutines.delay
import java.net.URLEncoder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun openExternalUrl(context: Context, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) return
    try {
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
        customTabsIntent.launchUrl(context, Uri.parse(trimmed))
    } catch (_: Exception) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // No browser available
        }
    }
}

fun shareViaWhatsApp(context: Context, message: String) {
    val encoded = try {
        URLEncoder.encode(message, "UTF-8")
    } catch (_: Exception) {
        message
    }
    val waUrl = "https://wa.me/?text=$encoded"
    try {
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            setPackage("com.whatsapp")
        }
        context.startActivity(waIntent)
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
        } catch (_: Exception) {
            val shareIntent = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                },
                "Share via"
            )
            context.startActivity(shareIntent)
        }
    }
}

fun buildBattleInviteUrl(
    testId: String,
    challenger: String,
    score: Int,
    timeSeconds: Double,
): String {
    val encId = URLEncoder.encode(testId, "UTF-8")
    val encChallenger = URLEncoder.encode(challenger.take(40), "UTF-8")
    val formattedTime = String.format(java.util.Locale.US, "%.1f", timeSeconds)
    return "https://vendy.app/?battle_test_id=$encId&challenger=$encChallenger&target_score=$score&target_time=$formattedTime"
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CosmicCardBorder,
    containerColor: Color = CosmicSurface.copy(alpha = 0.84f),
    cornerRadius: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun VipCrownBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(SolarGold.copy(alpha = 0.24f), ElectricViolet.copy(alpha = 0.24f))
                ),
                shape = RoundedCornerShape(50),
            )
            .border(1.dp, SolarGold.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = "VIP Crown",
            tint = SolarGold,
            modifier = Modifier.size(if (compact) 12.dp else 14.dp),
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = "VIP",
            color = SolarGold,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
fun FounderTrophyBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(NeonCyan.copy(alpha = 0.14f), RoundedCornerShape(50))
            .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = "VIP Founder Trophy",
            tint = NeonCyan,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "Founder",
            color = NeonCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun CosmicRankPill(rankBadge: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(ElectricViolet.copy(alpha = 0.18f), RoundedCornerShape(50))
            .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = ElectricViolet,
            modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = rankBadge,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private data class ConfettiBit(
    val startX: Float,
    val startY: Float,
    val angle: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
)

@Composable
fun NeonConfettiBurst(
    triggerKey: Int,
    dataSaver: Boolean,
    modifier: Modifier = Modifier,
) {
    if (triggerKey <= 0 || dataSaver) return
    var progress by remember(triggerKey) { mutableFloatStateOf(0f) }
    val particles = remember(triggerKey) {
        val rnd = Random(triggerKey * 997)
        val colors = listOf(NeonCyan, SolarGold, ElectricViolet, Color(0xFFF472B6), Color.White)
        List(56) { i ->
            ConfettiBit(
                startX = 0.25f + rnd.nextFloat() * 0.5f,
                startY = 0.30f + rnd.nextFloat() * 0.15f,
                angle = rnd.nextFloat() * (2f * PI.toFloat()),
                speed = 180f + rnd.nextFloat() * 340f,
                size = 5f + rnd.nextFloat() * 7f,
                color = colors[i % colors.size],
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress = 0f
        val steps = 36
        for (i in 1..steps) {
            progress = i.toFloat() / steps.toFloat()
            delay(32)
        }
    }

    if (progress < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val gravity = 280f * progress * progress
            particles.forEach { p ->
                val dx = cos(p.angle) * p.speed * progress
                val dy = sin(p.angle) * p.speed * progress + gravity
                val x = size.width * p.startX + dx
                val y = size.height * p.startY + dy
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.size,
                    center = Offset(x, y),
                )
            }
        }
    }
}

@Composable
fun CosmicGradientBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                Brush.horizontalGradient(listOf(NeonCyan, ElectricViolet)),
                shape = RoundedCornerShape(50),
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            color = DeepSpaceBg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
