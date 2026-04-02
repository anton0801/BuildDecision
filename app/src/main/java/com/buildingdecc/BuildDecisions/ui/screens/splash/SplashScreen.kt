package com.buildingdecc.BuildDecisions.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onSplashDone: () -> Unit) {
    var animPhase by remember { mutableStateOf(0) }

    // Orchestrated animation phases
    val logoAlpha by animateFloatAsState(
        targetValue = if (animPhase >= 1) 1f else 0f,
        animationSpec = tween(700, easing = EaseOut),
        label = "logo_alpha"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (animPhase >= 1) 1f else 0.5f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "logo_scale"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (animPhase >= 2) 1f else 0f,
        animationSpec = tween(600, easing = EaseOut),
        label = "title_alpha"
    )
    val titleOffset by animateFloatAsState(
        targetValue = if (animPhase >= 2) 0f else 30f,
        animationSpec = tween(600, easing = EaseOut),
        label = "title_offset"
    )
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (animPhase >= 3) 1f else 0f,
        animationSpec = tween(500),
        label = "subtitle_alpha"
    )
    val circleScale1 by animateFloatAsState(
        targetValue = if (animPhase >= 1) 1f else 0f,
        animationSpec = tween(900, easing = EaseOut),
        label = "circle1"
    )
    val circleScale2 by animateFloatAsState(
        targetValue = if (animPhase >= 1) 1f else 0f,
        animationSpec = tween(1100, easing = EaseOut),
        label = "circle2"
    )

    // Rotating ring
    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "ring_rotation"
    )

    LaunchedEffect(Unit) {
        delay(100); animPhase = 1
        delay(500); animPhase = 2
        delay(400); animPhase = 3
        delay(900); onSplashDone()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BDColors.GradientSplash),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background circles
        Box(
            modifier = Modifier
                .size(350.dp)
                .scale(circleScale1)
                .background(Color.White.copy(alpha = 0.04f), CircleShape)
                .align(Alignment.Center)
        )
        Box(
            modifier = Modifier
                .size(280.dp)
                .scale(circleScale2)
                .background(Color.White.copy(alpha = 0.06f), CircleShape)
                .align(Alignment.Center)
        )

        // Rotating dotted ring
        Canvas(
            modifier = Modifier
                .size(200.dp)
                .rotate(ringRotation)
        ) {
            val r = size.minDimension / 2f
            val dotCount = 12
            repeat(dotCount) { i ->
                val angle = (i * 360f / dotCount) * (Math.PI / 180f)
                val x = center.x + (r - 10f) * kotlin.math.cos(angle).toFloat()
                val y = center.y + (r - 10f) * kotlin.math.sin(angle).toFloat()
                drawCircle(
                    color = Color.White.copy(alpha = if (i % 3 == 0) 0.5f else 0.2f),
                    radius = if (i % 3 == 0) 5f else 3f,
                    center = Offset(x, y)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo Icon
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Construction,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            // App name
            Text(
                text = "Build",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier
                    .alpha(titleAlpha)
                    .offset(y = titleOffset.dp)
            )
            Text(
                text = "Decisions",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Light,
                color = BDColors.AccentLight,
                letterSpacing = 4.sp,
                modifier = Modifier
                    .alpha(titleAlpha)
                    .offset(y = titleOffset.dp)
            )

            Spacer(Modifier.height(16.dp))

            // Divider line
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(2.dp)
                    .alpha(subtitleAlpha)
                    .background(BDColors.AccentLight.copy(alpha = 0.6f), RoundedCornerShape(1.dp))
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Choose the best renovation option",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(subtitleAlpha)
                    .padding(horizontal = 40.dp)
            )
        }
    }
}
