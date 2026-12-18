package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun ZenvySplashScreen(
    appName: String = "ZENVY",
    logoImageBase64: String = "",
    modifier: Modifier = Modifier
) {
    val resolvedName = appName.ifBlank { "ZENVY" }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("zenvy_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            ZenvyPandaLogoMark(
                logoImageBase64 = logoImageBase64,
                contentDescription = "$resolvedName panda logo",
                maxWidthPx = 280,
                modifier = Modifier.size(144.dp)
            )

            if (!resolvedName.equals("ZENVY", ignoreCase = true) || logoImageBase64.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = resolvedName,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "LADIES FASHION BOUTIQUE",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(28.dp))

            CutePandaAnimation(
                isRunning = true,
                modifier = Modifier.size(142.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Loading...",
                style = MaterialTheme.typography.bodyMedium.copy(
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ZenvyPandaLogoMark(
    modifier: Modifier = Modifier,
    logoImageBase64: String = "",
    contentDescription: String = "ZENVY panda logo",
    showBorder: Boolean = true,
    maxWidthPx: Int = 180
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFFF1E5D7),
        border = if (showBorder) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = modifier
    ) {
        if (logoImageBase64.isNotBlank()) {
            FastCachedBase64Image(
                dataUrl = logoImageBase64,
                contentDescription = contentDescription,
                maxWidthPx = maxWidthPx,
                contentScale = ContentScale.Crop,
                placeholderColor = Color(0xFFF1E5D7),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            FastCachedDrawableImage(
                drawableResId = R.drawable.img_zenvy_panda_logo_1797581451031,
                contentDescription = contentDescription,
                maxWidthPx = maxWidthPx,
                contentScale = ContentScale.Crop,
                placeholderColor = Color(0xFFF1E5D7),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

private val PandaBlack = Color(0xFF181818)
private val PandaWhite = Color(0xFFFFFFFF)
private val BlushPink = Color(0xFFF3B5BE)
private val GroundBeige = Color(0xFFE6DDD0)

@Composable
fun CutePandaAnimation(
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "cute_panda")
    val animPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isRunning) 620 else 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "panda_phase"
    )
    val smilePath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sinVal = sin(animPhase.toDouble()).toFloat()
        val absSin = abs(sinVal)

        val bounce = if (isRunning) -absSin * (h * 0.055f) else -absSin * (h * 0.025f)
        val legSwing = if (isRunning) sinVal * 28f else 0f
        val backArmSwing = if (isRunning) -legSwing * 0.8f else sinVal * 5f
        val waveAngle = -125f + sinVal * 22f
        val headTilt = sinVal * 4f

        val cx = w * 0.5f
        val groundY = h * 0.86f
        val shadowScale = 1f - absSin * (if (isRunning) 0.14f else 0.06f)

        drawOval(
            color = GroundBeige,
            topLeft = Offset(cx - (w * 0.24f * shadowScale), groundY - 4f),
            size = Size(w * 0.48f * shadowScale, h * 0.065f)
        )

        if (isRunning) {
            val shift = (animPhase / (2f * Math.PI.toFloat()))
            val x1 = w * (0.14f - shift * 0.10f)
            drawLine(
                color = GroundBeige,
                start = Offset(x1, groundY - h * 0.14f),
                end = Offset(x1 + w * 0.08f, groundY - h * 0.14f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = GroundBeige,
                start = Offset(x1 + 4f, groundY - h * 0.24f),
                end = Offset(x1 + w * 0.07f, groundY - h * 0.24f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }

        // Back leg
        rotate(degrees = -legSwing, pivot = Offset(cx - w * 0.06f, h * 0.65f + bounce)) {
            drawRoundRect(
                color = PandaBlack,
                topLeft = Offset(cx - w * 0.12f, h * 0.63f + bounce),
                size = Size(w * 0.11f, h * 0.18f),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }

        // Resting arm
        rotate(degrees = backArmSwing, pivot = Offset(cx - w * 0.10f, h * 0.50f + bounce)) {
            drawRoundRect(
                color = PandaBlack,
                topLeft = Offset(cx - w * 0.16f, h * 0.49f + bounce),
                size = Size(w * 0.095f, h * 0.16f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }

        // White body + clean black stroke
        drawOval(
            color = PandaWhite,
            topLeft = Offset(cx - w * 0.17f, h * 0.46f + bounce),
            size = Size(w * 0.34f, h * 0.28f)
        )
        drawOval(
            color = PandaBlack,
            topLeft = Offset(cx - w * 0.17f, h * 0.46f + bounce),
            size = Size(w * 0.34f, h * 0.28f),
            style = Stroke(width = 3.2f)
        )

        // Little tail
        drawCircle(
            color = PandaBlack,
            radius = w * 0.04f,
            center = Offset(cx - w * 0.18f, h * 0.62f + bounce)
        )

        // Front leg
        rotate(degrees = legSwing, pivot = Offset(cx + w * 0.05f, h * 0.65f + bounce)) {
            drawRoundRect(
                color = PandaBlack,
                topLeft = Offset(cx + w * 0.01f, h * 0.63f + bounce),
                size = Size(w * 0.11f, h * 0.18f),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }

        // Waving arm
        rotate(degrees = waveAngle, pivot = Offset(cx + w * 0.14f, h * 0.50f + bounce)) {
            drawRoundRect(
                color = PandaBlack,
                topLeft = Offset(cx + w * 0.10f, h * 0.49f + bounce),
                size = Size(w * 0.095f, h * 0.17f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawCircle(
                color = BlushPink,
                radius = w * 0.025f,
                center = Offset(cx + w * 0.147f, h * 0.63f + bounce)
            )
        }

        // Head
        val headCenter = Offset(cx + w * 0.01f, h * 0.34f + bounce)
        rotate(degrees = headTilt, pivot = headCenter) {
            drawCircle(
                color = PandaBlack,
                radius = w * 0.075f,
                center = Offset(headCenter.x - w * 0.15f, headCenter.y - w * 0.14f)
            )
            drawCircle(
                color = PandaBlack,
                radius = w * 0.075f,
                center = Offset(headCenter.x + w * 0.15f, headCenter.y - w * 0.14f)
            )
            drawCircle(color = PandaWhite, radius = w * 0.19f, center = headCenter)
            drawCircle(
                color = PandaBlack,
                radius = w * 0.19f,
                center = headCenter,
                style = Stroke(width = 3.2f)
            )
            drawOval(
                color = PandaBlack,
                topLeft = Offset(headCenter.x - w * 0.11f, headCenter.y - w * 0.06f),
                size = Size(w * 0.085f, w * 0.105f)
            )
            drawOval(
                color = PandaBlack,
                topLeft = Offset(headCenter.x + w * 0.04f, headCenter.y - w * 0.06f),
                size = Size(w * 0.085f, w * 0.105f)
            )
            drawCircle(
                color = PandaWhite,
                radius = w * 0.019f,
                center = Offset(headCenter.x - w * 0.06f, headCenter.y - w * 0.015f)
            )
            drawCircle(
                color = PandaWhite,
                radius = w * 0.019f,
                center = Offset(headCenter.x + w * 0.09f, headCenter.y - w * 0.015f)
            )
            drawCircle(
                color = BlushPink,
                radius = w * 0.032f,
                center = Offset(headCenter.x - w * 0.12f, headCenter.y + w * 0.06f)
            )
            drawCircle(
                color = BlushPink,
                radius = w * 0.032f,
                center = Offset(headCenter.x + w * 0.135f, headCenter.y + w * 0.06f)
            )
            drawOval(
                color = PandaBlack,
                topLeft = Offset(headCenter.x - w * 0.012f, headCenter.y + w * 0.025f),
                size = Size(w * 0.045f, w * 0.03f)
            )

            smilePath.reset()
            smilePath.moveTo(headCenter.x - w * 0.02f, headCenter.y + w * 0.072f)
            smilePath.quadraticTo(
                headCenter.x + w * 0.01f,
                headCenter.y + w * 0.105f,
                headCenter.x + w * 0.045f,
                headCenter.y + w * 0.072f
            )
            drawPath(
                path = smilePath,
                color = PandaBlack,
                style = Stroke(width = 2.6f, cap = StrokeCap.Round)
            )
        }
    }
}
