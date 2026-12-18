package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.util.ImageCompressionUtil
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
    showBorder: Boolean = true
) {
    val customBitmap = remember(logoImageBase64) {
        if (logoImageBase64.isNotBlank()) {
            ImageCompressionUtil.decodeBase64DataUrl(logoImageBase64)?.asImageBitmap()
        } else {
            null
        }
    }

    Surface(
        shape = CircleShape,
        color = Color(0xFFF1E5D7),
        border = if (showBorder) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = modifier
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_zenvy_panda_logo_1797581451031),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun CutePandaAnimation(
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "cute_panda")

    val stridePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isRunning) 520 else 920, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stride_phase"
    )

    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val trackShift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "track_shift"
    )

    val pandaBlack = Color(0xFF181818)
    val pandaWhite = Color(0xFFFFFFFF)
    val blushPink = Color(0xFFF3B5BE)
    val groundBeige = Color(0xFFE6DDD0)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bounce = if (isRunning) {
            -abs(sin(stridePhase.toDouble())).toFloat() * (h * 0.065f)
        } else {
            -abs(sin(stridePhase.toDouble())).toFloat() * (h * 0.03f)
        }
        val legSwing = if (isRunning) sin(stridePhase.toDouble()).toFloat() * 32f else 0f
        val backArmSwing = if (isRunning) -legSwing * 0.85f else sin(stridePhase.toDouble()).toFloat() * 6f
        val waveAngle = -125f + sin(wavePhase.toDouble()).toFloat() * 24f
        val headTilt = sin(wavePhase.toDouble()).toFloat() * 5f

        val cx = w * 0.5f
        val groundY = h * 0.86f

        // Animated ground shadow
        val shadowScale = if (isRunning) {
            1f - abs(sin(stridePhase.toDouble())).toFloat() * 0.18f
        } else {
            1f - abs(sin(stridePhase.toDouble())).toFloat() * 0.08f
        }
        drawOval(
            color = groundBeige,
            topLeft = Offset(cx - (w * 0.24f * shadowScale), groundY - 4f),
            size = Size(w * 0.48f * shadowScale, h * 0.07f)
        )

        // Running speed lines when in running mode
        if (isRunning) {
            for (i in 0..2) {
                val dashOffset = ((trackShift + i * 0.33f) % 1f)
                val lineX = w * (0.14f - dashOffset * 0.12f)
                val lineY = groundY - h * (0.12f + i * 0.09f)
                drawLine(
                    color = groundBeige,
                    start = Offset(lineX, lineY),
                    end = Offset(lineX + w * 0.08f, lineY),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Left / back leg
        rotate(degrees = -legSwing, pivot = Offset(cx - w * 0.06f, h * 0.65f + bounce)) {
            drawRoundRect(
                color = pandaBlack,
                topLeft = Offset(cx - w * 0.12f, h * 0.63f + bounce),
                size = Size(w * 0.11f, h * 0.18f),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }

        // Left / resting arm
        rotate(degrees = backArmSwing, pivot = Offset(cx - w * 0.10f, h * 0.50f + bounce)) {
            drawRoundRect(
                color = pandaBlack,
                topLeft = Offset(cx - w * 0.16f, h * 0.49f + bounce),
                size = Size(w * 0.095f, h * 0.16f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }

        // Chubby white body with clean black outline
        drawOval(
            color = pandaWhite,
            topLeft = Offset(cx - w * 0.17f, h * 0.46f + bounce),
            size = Size(w * 0.34f, h * 0.28f)
        )
        drawOval(
            color = pandaBlack,
            topLeft = Offset(cx - w * 0.17f, h * 0.46f + bounce),
            size = Size(w * 0.34f, h * 0.28f),
            style = Stroke(width = 3.5f)
        )

        // Little black tail
        drawCircle(
            color = pandaBlack,
            radius = w * 0.042f,
            center = Offset(cx - w * 0.18f, h * 0.62f + bounce)
        )

        // Right / front leg
        rotate(degrees = legSwing, pivot = Offset(cx + w * 0.05f, h * 0.65f + bounce)) {
            drawRoundRect(
                color = pandaBlack,
                topLeft = Offset(cx + w * 0.01f, h * 0.63f + bounce),
                size = Size(w * 0.11f, h * 0.18f),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }

        // Right arm raised & waving cheerfully!
        val wavePivot = Offset(cx + w * 0.14f, h * 0.50f + bounce)
        rotate(degrees = waveAngle, pivot = wavePivot) {
            drawRoundRect(
                color = pandaBlack,
                topLeft = Offset(cx + w * 0.10f, h * 0.49f + bounce),
                size = Size(w * 0.095f, h * 0.17f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Cute pink paw pad on waving paw
            drawCircle(
                color = blushPink,
                radius = w * 0.026f,
                center = Offset(cx + w * 0.147f, h * 0.63f + bounce)
            )
        }

        // Head group with joyful tilt
        val headCenter = Offset(cx + w * 0.01f, h * 0.34f + bounce)
        rotate(degrees = headTilt, pivot = headCenter) {
            // Ears
            drawCircle(
                color = pandaBlack,
                radius = w * 0.075f,
                center = Offset(headCenter.x - w * 0.15f, headCenter.y - w * 0.14f)
            )
            drawCircle(
                color = pandaBlack,
                radius = w * 0.075f,
                center = Offset(headCenter.x + w * 0.15f, headCenter.y - w * 0.14f)
            )

            // Head base
            drawCircle(
                color = pandaWhite,
                radius = w * 0.19f,
                center = headCenter
            )
            drawCircle(
                color = pandaBlack,
                radius = w * 0.19f,
                center = headCenter,
                style = Stroke(width = 3.5f)
            )

            // Eye patches
            drawOval(
                color = pandaBlack,
                topLeft = Offset(headCenter.x - w * 0.11f, headCenter.y - w * 0.06f),
                size = Size(w * 0.085f, w * 0.105f)
            )
            drawOval(
                color = pandaBlack,
                topLeft = Offset(headCenter.x + w * 0.04f, headCenter.y - w * 0.06f),
                size = Size(w * 0.085f, w * 0.105f)
            )

            // Sparkly eyes
            drawCircle(
                color = pandaWhite,
                radius = w * 0.019f,
                center = Offset(headCenter.x - w * 0.06f, headCenter.y - w * 0.015f)
            )
            drawCircle(
                color = pandaWhite,
                radius = w * 0.019f,
                center = Offset(headCenter.x + w * 0.09f, headCenter.y - w * 0.015f)
            )

            // Rosy cheeks
            drawCircle(
                color = blushPink,
                radius = w * 0.032f,
                center = Offset(headCenter.x - w * 0.12f, headCenter.y + w * 0.06f)
            )
            drawCircle(
                color = blushPink,
                radius = w * 0.032f,
                center = Offset(headCenter.x + w * 0.135f, headCenter.y + w * 0.06f)
            )

            // Nose
            drawOval(
                color = pandaBlack,
                topLeft = Offset(headCenter.x - w * 0.012f, headCenter.y + w * 0.025f),
                size = Size(w * 0.045f, w * 0.03f)
            )

            // Cute happy smile curve
            val smilePath = Path().apply {
                moveTo(headCenter.x - w * 0.02f, headCenter.y + w * 0.072f)
                quadraticTo(
                    headCenter.x + w * 0.01f,
                    headCenter.y + w * 0.105f,
                    headCenter.x + w * 0.045f,
                    headCenter.y + w * 0.072f
                )
            }
            drawPath(
                path = smilePath,
                color = pandaBlack,
                style = Stroke(width = 2.6f, cap = StrokeCap.Round)
            )
        }
    }
}
