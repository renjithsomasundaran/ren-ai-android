package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.agent.AgentStatus
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TealPulse
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AiVoiceOrb(
    status: AgentStatus,
    rmsLevel: Float,
    modifier: Modifier = Modifier,
    size: Dp = 172.dp
) {
    val primaryColor by animateColorAsState(
        targetValue = when (status) {
            AgentStatus.Listening -> TealPulse
            is AgentStatus.Thinking, is AgentStatus.Planning -> CyberPurple
            is AgentStatus.Executing -> ElectricBlue
            is AgentStatus.AwaitingApproval -> AmberAlert
            is AgentStatus.Completed -> SignalGreen
            is AgentStatus.Failed -> EmergencyRed
            AgentStatus.Idle -> ElectricBlue
        },
        animationSpec = tween(350),
        label = "orbPrimary"
    )
    val secondaryColor by animateColorAsState(
        targetValue = when (status) {
            AgentStatus.Listening -> ElectricBlue
            is AgentStatus.Thinking, is AgentStatus.Planning -> ElectricBlue
            is AgentStatus.Executing -> CyberPurple
            is AgentStatus.AwaitingApproval -> CyberPurple
            is AgentStatus.Completed -> TealPulse
            is AgentStatus.Failed -> CyberPurple
            AgentStatus.Idle -> CyberPurple
        },
        animationSpec = tween(350),
        label = "orbSecondary"
    )

    val isActive = status != AgentStatus.Idle && status !is AgentStatus.Completed && status !is AgentStatus.Failed
    val transition = rememberInfiniteTransition(label = "orbAnim")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isActive) 3400 else 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbSpin"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (status == AgentStatus.Listening) 650 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbPulse"
    )

    val dynamicBoost = if (status == AgentStatus.Listening) 1f + (rmsLevel * 0.25f) else pulse

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "REN AI voice assistant orb" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = this.size.minDimension * 0.28f * dynamicBoost

            // Soft outer aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = if (isActive) 0.42f else 0.26f),
                        secondaryColor.copy(alpha = if (isActive) 0.18f else 0.1f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = this.size.minDimension * 0.5f
                ),
                radius = this.size.minDimension * 0.5f,
                center = center
            )

            // Outer orbital energy arcs
            rotate(degrees = spin, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(primaryColor.copy(alpha = 0.85f), Color.Transparent, secondaryColor.copy(alpha = 0.8f), Color.Transparent)
                    ),
                    startAngle = 0f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius * 1.48f, center.y - baseRadius * 1.48f),
                    size = Size(baseRadius * 2.96f, baseRadius * 2.96f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            rotate(degrees = -spin * 0.75f, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(secondaryColor.copy(alpha = 0.7f), Color.Transparent, primaryColor.copy(alpha = 0.65f))
                    ),
                    startAngle = 90f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius * 1.24f, center.y - baseRadius * 1.24f),
                    size = Size(baseRadius * 2.48f, baseRadius * 2.48f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Inner glowing core sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        primaryColor.copy(alpha = 0.95f),
                        secondaryColor.copy(alpha = 0.88f),
                        Color(0xFF0A1230)
                    ),
                    center = Offset(center.x - baseRadius * 0.25f, center.y - baseRadius * 0.25f),
                    radius = baseRadius * 1.25f
                ),
                radius = baseRadius,
                center = center
            )

            // Crisp rim highlight
            drawCircle(
                color = Color.White.copy(alpha = 0.3f),
                radius = baseRadius,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
    }
}

@Composable
fun VoiceWaveform(
    active: Boolean,
    rmsLevel: Float,
    color: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 18
) {
    val transition = rememberInfiniteTransition(label = "waveAnim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Row(
        modifier = modifier.height(28.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(width = (barCount * 7).dp, height = 28.dp)) {
            val spacing = size.width / barCount
            val barWidth = (spacing * 0.55f).coerceAtLeast(3.dp.toPx())
            val centerY = size.height / 2f
            for (i in 0 until barCount) {
                val frac = if (active) {
                    val sine = (sin(phase + i * 0.55f) + 1f) / 2f
                    val env = 0.45f + rmsLevel * 0.55f
                    (0.18f + sine * 0.78f * env).coerceIn(0.15f, 1f)
                } else {
                    0.16f
                }
                val h = size.height * frac
                val x = i * spacing + (spacing - barWidth) / 2f
                drawRoundRect(
                    color = color.copy(alpha = if (active) 0.85f else 0.35f),
                    topLeft = Offset(x, centerY - h / 2f),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }
        }
    }
}
