package com.example.ui.screens.qibla

import android.content.Context
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calculator.QiblaCalculator
import com.example.service.CompassSensorManager
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaCompassScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val appSettings by viewModel.appSettings.collectAsState()
    val city = appSettings.selectedCity

    val sensorManager = remember { CompassSensorManager(context) }
    val compassState by sensorManager.compassState.collectAsState()

    DisposableEffect(Unit) {
        sensorManager.startListening()
        onDispose {
            sensorManager.stopListening()
        }
    }

    val qiblaAngle = remember(city.latitude, city.longitude) {
        QiblaCalculator.calculateQiblaBearing(city.latitude, city.longitude)
    }

    val distanceKm = remember(city.latitude, city.longitude) {
        QiblaCalculator.calculateDistanceToKaaba(city.latitude, city.longitude)
    }

    // Relative angle between current heading and Qibla target
    val diffAngle = remember(compassState.azimuthDegrees, qiblaAngle) {
        var diff = qiblaAngle - compassState.azimuthDegrees
        while (diff < -180) diff += 360
        while (diff > 180) diff -= 360
        diff
    }

    val isAligned = abs(diffAngle) <= 3.5

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            triggerCompassVibrate(context)
        }
        wasAligned = isAligned
    }

    val animatedHeading by animateFloatAsState(
        targetValue = -compassState.azimuthDegrees,
        animationSpec = tween(durationMillis = 100),
        label = "compass_rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ImmersiveBackground)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(
                text = "Kıble Pusulası",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ImmersiveTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "📍 ${city.displayName} • ${qiblaAngle.toInt()}° Kuzey-Doğu",
                style = MaterialTheme.typography.bodyMedium,
                color = ImmersivePrimary
            )
        }

        // Center Compass Visualizer
        Box(
            modifier = Modifier
                .size(310.dp)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            // Alignment Glow Effect
            if (isAligned) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ImmersivePrimary.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )
            }

            // Outer Fixed Compass Dial & Needle
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedHeading)
            ) {
                val center = Offset(size.width / 2, size.height / 2)
                val radius = size.minDimension / 2 - 16.dp.toPx()

                // Draw Outer Ring
                drawCircle(
                    color = if (isAligned) ImmersivePrimary else ImmersiveOutline.copy(alpha = 0.5f),
                    radius = radius,
                    style = Stroke(width = if (isAligned) 4.dp.toPx() else 2.dp.toPx())
                )

                // Draw Ticks (every 30 degrees)
                for (deg in 0 until 360 step 15) {
                    val angleRad = Math.toRadians(deg.toDouble())
                    val isMajor = deg % 90 == 0
                    val isSemiMajor = deg % 30 == 0
                    val tickLen = if (isMajor) 18.dp.toPx() else if (isSemiMajor) 12.dp.toPx() else 6.dp.toPx()
                    val strokeW = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()
                    val tickColor = if (deg == 0) Color(0xFFEF5350) else ImmersiveOutline

                    val startX = center.x + (radius - tickLen) * sin(angleRad).toFloat()
                    val startY = center.y - (radius - tickLen) * cos(angleRad).toFloat()
                    val endX = center.x + radius * sin(angleRad).toFloat()
                    val endY = center.y - radius * cos(angleRad).toFloat()

                    drawLine(
                        color = tickColor,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = strokeW
                    )
                }

                // Draw Kaaba Marker on Compass Dial
                val qiblaRad = Math.toRadians(qiblaAngle)
                val kaabaX = center.x + (radius - 28.dp.toPx()) * sin(qiblaRad).toFloat()
                val kaabaY = center.y - (radius - 28.dp.toPx()) * cos(qiblaRad).toFloat()

                drawCircle(
                    color = ImmersivePrimary,
                    radius = 12.dp.toPx(),
                    center = Offset(kaabaX, kaabaY)
                )
                drawCircle(
                    color = ImmersiveOnPrimary,
                    radius = 8.dp.toPx(),
                    center = Offset(kaabaX, kaabaY)
                )
            }

            // Fixed Center Pointer / Kaaba Indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(
                            if (isAligned) ImmersivePrimary else ImmersiveSurfaceCard,
                            CircleShape
                        )
                        .border(
                            2.dp,
                            if (isAligned) ImmersiveOnPrimaryContainer else ImmersiveOutline,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🕋",
                        fontSize = 30.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${compassState.azimuthDegrees.toInt()}°",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isAligned) ImmersivePrimary else ImmersiveTextPrimary
                )
            }
        }

        // Status Feedback Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (isAligned) ImmersivePrimary else ImmersiveSurfaceCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, if (isAligned) ImmersivePrimary else ImmersiveOutline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isAligned) Icons.Default.CheckCircle else Icons.Default.Explore,
                        contentDescription = null,
                        tint = if (isAligned) ImmersiveOnPrimary else ImmersivePrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAligned) "Kıbleye Doğru Yöneldiniz! 🕋" else "Kıble Hedefi: ${qiblaAngle.toInt()}° GB",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isAligned) ImmersiveOnPrimary else ImmersiveTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Mekke-i Mükerreme'ye Kuş Uçuşu Mesafe: ${distanceKm.toInt()} km",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isAligned) ImmersiveOnPrimary.copy(alpha = 0.85f) else ImmersiveTextMuted
                )
            }
        }

        // Sensor Calibration Tip
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ImmersiveSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = ImmersivePrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Doğru açı tespiti için cihazınızı manyetik metal ve elektronik eşyalardan uzak tutarak yatay konumda tutunuz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ImmersiveTextSecondary
                )
            }
        }
    }
}

private fun triggerCompassVibrate(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(80L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(80L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(80L)
            }
        }
    } catch (e: Exception) {
        // ignore
    }
}
