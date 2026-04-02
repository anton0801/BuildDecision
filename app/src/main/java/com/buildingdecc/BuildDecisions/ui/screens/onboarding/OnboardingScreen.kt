package com.buildingdecc.BuildDecisions.ui.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.buildingdecc.BuildDecisions.ui.screens.BDButton
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import kotlinx.coroutines.launch

data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
    val gradient: Brush,
    val accentColor: Color
)

val onboardingPages = listOf(
    OnboardingPage(
        "Compare Renovation\nOptions",
        "Side by side",
        "Create Budget, Standard, and Premium scenarios for any room. See all options at a glance before spending a dime.",
        Icons.Default.CompareArrows,
        Brush.linearGradient(listOf(Color(0xFF0D4F6C), Color(0xFF1A7FA8))),
        BDColors.PrimaryLight
    ),
    OnboardingPage(
        "Calculate Costs\nAccurately",
        "Know your budget",
        "Add materials with quantities and prices. The app calculates everything automatically so you always know exactly what each scenario costs.",
        Icons.Default.Calculate,
        Brush.linearGradient(listOf(Color(0xFF1A6B3C), Color(0xFF2ECC71))),
        BDColors.Budget
    ),
    OnboardingPage(
        "Choose the Best\nSolution",
        "Smart decisions",
        "Our Decision Helper analyzes cost, complexity, and timeline across all your scenarios and recommends the best option for your needs.",
        Icons.Default.EmojiEvents,
        Brush.linearGradient(listOf(Color(0xFFB87A10), Color(0xFFE8A020))),
        BDColors.Accent
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            OnboardingPage(page = onboardingPages[page])
        }

        // Navigation controls at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Page indicators
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(onboardingPages.size) { i ->
                    val width by animateDpAsState(
                        targetValue = if (pagerState.currentPage == i) 28.dp else 8.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "indicator_width"
                    )
                    val color by animateColorAsState(
                        targetValue = if (pagerState.currentPage == i) Color.White else Color.White.copy(alpha = 0.4f),
                        label = "indicator_color"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .background(color, RoundedCornerShape(4.dp))
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            if (pagerState.currentPage < onboardingPages.size - 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDone) {
                        Text("Skip", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                    ) {
                        Text("Next")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(16.dp))
                    }
                }
            } else {
                Button(
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BDColors.Primary)
                ) {
                    Icon(Icons.Default.RocketLaunch, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Get Started", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OnboardingPage(page: OnboardingPage) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val iconScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.3f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "icon_scale"
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(600, delayMillis = 200),
        label = "text_alpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "float")
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(2500, easing = EaseInOut), RepeatMode.Reverse),
        label = "float"
    )

    Box(
        modifier = Modifier.fillMaxSize().background(page.gradient),
        contentAlignment = Alignment.Center
    ) {
        // Background geometric decoration
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.05f), radius = size.width * 0.6f, center = Offset(size.width * 0.8f, size.height * 0.15f))
            drawCircle(Color.White.copy(alpha = 0.04f), radius = size.width * 0.4f, center = Offset(size.width * 0.1f, size.height * 0.8f))
        }

        Column(
            modifier = Modifier.padding(horizontal = 36.dp).padding(bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon Container
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(iconScale)
                    .offset(y = (-floatY).dp)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(40.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(page.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(72.dp))
            }

            Spacer(Modifier.height(40.dp))

            Text(
                text = page.subtitle.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 3.sp,
                modifier = Modifier.alpha(textAlpha)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = page.title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(textAlpha)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = page.description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(textAlpha)
            )
        }
    }
}
