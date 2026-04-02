package com.buildingdecc.BuildDecisions.ui.screens.welcome

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(onLogin: () -> Unit, onSignUp: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(100); visible = true }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(700),
        label = "welcome_alpha"
    )
    val slideUp by animateFloatAsState(
        targetValue = if (visible) 0f else 60f,
        animationSpec = tween(700, easing = EaseOut),
        label = "slide_up"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Top gradient hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(BDColors.GradientPrimary)
        ) {
            // Decorative floating shapes
            repeat(5) { i ->
                val infiniteTransition = rememberInfiniteTransition(label = "float$i")
                val y by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 12f,
                    animationSpec = infiniteRepeatable(
                        tween(2000 + i * 400, easing = EaseInOut),
                        RepeatMode.Reverse
                    ),
                    label = "float_y$i"
                )
                Box(
                    modifier = Modifier
                        .size((40 + i * 15).dp)
                        .offset(
                            x = (30 + i * 60).dp,
                            y = (80 + i * 30 - y.toInt()).dp
                        )
                        .alpha(0.1f + i * 0.04f)
                        .background(Color.White, if (i % 2 == 0) CircleShape else RoundedCornerShape(8.dp))
                )
            }

            // Hero illustration
            Column(
                modifier = Modifier.align(Alignment.Center).padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(36.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.HomeWork,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )
                }
                Spacer(Modifier.height(20.dp))
                Text("Build Decisions", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Black)
                Text("Your renovation planner", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.75f))
            }
        }

        // Bottom sheet content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(BDColors.Surface, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .alpha(alpha)
                .offset(y = slideUp.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(BDColors.Divider, RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.height(28.dp))

                Text(
                    "Plan. Compare. Decide.",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Create multiple renovation scenarios, compare costs and materials, then choose the best option for your project.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BDColors.OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(32.dp))

                // Feature highlights
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeatureChip(Icons.Default.CompareArrows, "Compare")
                    FeatureChip(Icons.Default.Calculate, "Calculate")
                    FeatureChip(Icons.Default.EmojiEvents, "Decide")
                }

                Spacer(Modifier.height(36.dp))

                BDButton("Create Account", onSignUp, modifier = Modifier.fillMaxWidth(), icon = Icons.Default.PersonAdd)
                Spacer(Modifier.height(12.dp))
                BDOutlinedButton("Log In", onLogin, modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Login)

                Spacer(Modifier.height(16.dp))
                Text(
                    "By continuing, you agree to our Terms & Privacy Policy",
                    style = MaterialTheme.typography.bodySmall,
                    color = BDColors.Placeholder,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FeatureChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(BDColors.Primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BDColors.Primary, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = BDColors.OnSurfaceVariant)
    }
}
