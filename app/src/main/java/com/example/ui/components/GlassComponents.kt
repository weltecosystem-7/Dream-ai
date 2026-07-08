package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.GlassDark
import com.example.ui.theme.HotPink

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val gradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0x1AFFFFFF), // Frosted white border start (10% alpha)
                Color(0x05FFFFFF)  // Very subtle white border end (2% alpha)
            )
        )
    }

    val baseModifier = modifier
        .clip(RoundedCornerShape(cornerRadius))
        .background(GlassDark)
        .border(
            width = 1.dp,
            brush = gradientBrush,
            shape = RoundedCornerShape(cornerRadius)
        )

    val finalModifier = if (onClick != null) {
        baseModifier.clickable(onClick = onClick)
    } else {
        baseModifier
    }

    Column(
        modifier = finalModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "glow_button"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "GlowPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ScalePulse"
    )

    val gradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(CyberViolet, HotPink)
        )
    }

    Box(
        modifier = modifier
            .testTag(testTag)
            .scale(pulseScale)
            .clip(RoundedCornerShape(12.dp))
            .background(gradientBrush)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PulseAgentAvatar(
    agentName: String,
    avatarColor: Color,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AvatarPulse")
    val borderAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AlphaPulse"
    )

    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ScalePulse"
    )

    val initialLetter = agentName.take(2).uppercase()

    Box(
        modifier = modifier.size(54.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glowing Background Ring for active state
        if (isActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(ringScale)
                    .clip(RoundedCornerShape(27.dp))
                    .background(avatarColor.copy(alpha = borderAlpha * 0.15f))
                    .border(
                        width = 1.5.dp,
                        color = avatarColor.copy(alpha = borderAlpha),
                        shape = RoundedCornerShape(27.dp)
                    )
            )
        }

        // Core Avatar Circle
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(avatarColor, avatarColor.copy(alpha = 0.5f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initialLetter,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CanvasSparkChart(
    data: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = ElectricCyan
) {
    if (data.isEmpty()) return

    Box(
        modifier = modifier
            .drawBehind {
                val path = androidx.compose.ui.graphics.Path()
                val width = size.width
                val height = size.height

                val max = data.maxOrNull() ?: 1f
                val min = data.minOrNull() ?: 0f
                val range = if (max == min) 1f else (max - min)

                val stepX = width / (data.size - 1)

                data.forEachIndexed { index, value ->
                    val x = index * stepX
                    val y = height - ((value - min) / range * height)

                    if (index == 0) {
                        path.moveTo(x, y)
                    } else {
                        path.lineTo(x, y)
                    }
                }

                drawPath(
                    path = path,
                    color = color,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 3.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    )
                )

                // Fill under the spark
                val fillPath = androidx.compose.ui.graphics.Path().apply {
                    addPath(path)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = 0.25f), Color.Transparent)
                    )
                )
            }
    )
}
