package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CelebrationBanner
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Dynamic minimalist vector logo for 44Days:
 * Rounded-square dark indigo/slate badge displaying exact calendar days left until the
 * first board exam (Feb 8, 2027), with a shrinking progress arc that shifts color from
 * Emerald (>15d) -> Amber (7-15d) -> Coral (<7d), and a trophy icon at 0.
 */
@Composable
fun FortyFourDaysLogo(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    daysLeft: Int = 44
) {
    val clampedDays = daysLeft.coerceIn(0, 44)
    val arcFraction = clampedDays.toFloat() / 44f
    val targetSweep = if (clampedDays == 0) 360f else (arcFraction * 330f).coerceAtLeast(18f)
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "logo_days_sweep"
    )

    val (arcStart, arcEnd) = when {
        clampedDays == 0 -> AmberBright to EmeraldBright
        clampedDays > 15 -> EmeraldBright to CyanBright
        clampedDays >= 7 -> AmberBright to Color(0xFFFBBF24)
        else -> Color(0xFFFB7185) to Color(0xFFF43F5E)
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = if (clampedDays == 0) {
                    "44Days — Board Exam Day Trophy"
                } else {
                    "44Days — $clampedDays days left until first board exam"
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val corner = w * 0.26f

            // Rounded dark indigo-slate badge
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF141C2F), Color(0xFF0C1222)),
                    start = Offset.Zero,
                    end = Offset(w, h)
                ),
                cornerRadius = CornerRadius(corner, corner)
            )
            // Subtle inner edge highlight
            drawRoundRect(
                color = Color(0xFF283A5C),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = w * 0.025f)
            )

            // Faint ring track
            val pad = w * 0.145f
            val arcSize = Size(w - pad * 2f, h - pad * 2f)
            drawArc(
                color = Color(0xFF223352),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = w * 0.085f)
            )

            // Soft outer glow arc
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(arcStart, arcEnd),
                    start = Offset(0f, h),
                    end = Offset(w, 0f)
                ),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                alpha = 0.28f,
                style = Stroke(width = w * 0.16f, cap = StrokeCap.Round)
            )

            // Crisp shrinking progress arc
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(arcStart, arcEnd),
                    start = Offset(0f, h),
                    end = Offset(w, 0f)
                ),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = w * 0.082f, cap = StrokeCap.Round)
            )

            // Upward spark/chevron momentum accent
            val chevron = Path().apply {
                moveTo(w * 0.72f, h * 0.22f)
                lineTo(w * 0.85f, h * 0.14f)
                lineTo(w * 0.81f, h * 0.29f)
                lineTo(w * 0.78f, h * 0.23f)
                close()
            }
            drawPath(
                path = chevron,
                brush = Brush.linearGradient(listOf(arcStart, arcEnd))
            )
        }

        if (clampedDays == 0) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = AmberBright,
                modifier = Modifier.size(size * 0.44f)
            )
        } else {
            Text(
                text = "$clampedDays",
                color = Color(0xFFF8FAFC),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * (if (clampedDays >= 10) 0.35f else 0.40f)).sp,
                letterSpacing = (-0.8).sp
            )
        }
    }
}

@Composable
fun AnimatedProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    strokeWidth: Dp = 11.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    accentStart: Color = EmeraldBright,
    accentEnd: Color = CyanBright,
    content: @Composable () -> Unit
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = clamped * 360f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "ring_sweep"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedSweep > 0.5f) {
                // Soft glow under active arc
                drawArc(
                    brush = Brush.linearGradient(listOf(accentStart, accentEnd)),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    alpha = 0.22f,
                    style = Stroke(width = strokePx * 1.55f, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.linearGradient(listOf(accentStart, accentEnd)),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

private data class ConfettiPiece(
    val angleRad: Double,
    val speed: Float,
    val size: Float,
    val color: Color,
    val isCircle: Boolean
)

@Composable
fun CelebrationOverlay(
    banner: CelebrationBanner?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(banner?.id) {
        if (banner != null) {
            delay(4800L)
            onDismiss()
        }
    }

    val burstProgress = remember(banner?.id) { Animatable(0f) }
    val pieces = remember(banner?.id) {
        val rng = Random(banner?.id ?: 44L)
        val palette = listOf(EmeraldBright, CyanBright, AmberBright, Color(0xFFA78BFA), Color(0xFFFB7185))
        List(36) {
            ConfettiPiece(
                angleRad = rng.nextDouble(0.0, Math.PI * 2.0),
                speed = rng.nextFloat() * 0.65f + 0.35f,
                size = rng.nextFloat() * 7f + 5f,
                color = palette[it % palette.size],
                isCircle = it % 2 == 0
            )
        }
    }

    LaunchedEffect(banner?.id) {
        if (banner != null) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (banner != null && burstProgress.value < 0.99f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val origin = Offset(size.width / 2f, size.height * 0.16f)
                val t = burstProgress.value
                val alpha = (1f - t).coerceIn(0f, 1f)
                val maxDist = size.minDimension * 0.45f
                pieces.forEach { p ->
                    val dist = maxDist * p.speed * t
                    val x = origin.x + (cos(p.angleRad) * dist).toFloat()
                    val y = origin.y + (sin(p.angleRad) * dist).toFloat() + (t * t * 140f)
                    if (p.isCircle) {
                        drawCircle(
                            color = p.color.copy(alpha = alpha),
                            radius = p.size,
                            center = Offset(x, y)
                        )
                    } else {
                        drawRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(x - p.size, y - p.size / 2f),
                            size = Size(p.size * 2f, p.size)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = banner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (banner != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(AmberBright, EmeraldBright, CyanBright)),
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(AmberBright.copy(alpha = 0.18f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = AmberBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = banner.headline,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = banner.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss celebration",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
