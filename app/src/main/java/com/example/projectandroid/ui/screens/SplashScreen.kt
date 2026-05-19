package com.example.projectandroid.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun AnimatedSplashScreen(onFinished: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    
    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "alpha"
    )

    val scaleAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1.2f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "infinite")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(3000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF000000),
                        Color(0xFF1A1A1A),
                        Color(0xFF333333)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background patterns
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(rotation) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Yellow.copy(alpha = 0.1f), Color.Transparent),
                        center = center,
                        radius = size.minDimension
                    ),
                    radius = size.minDimension,
                    center = center
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scaleAnim.value)
                .padding(20.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Glow effect
                Canvas(modifier = Modifier.size(140.dp)) {
                    drawCircle(
                        color = Color.Yellow.copy(alpha = 0.2f * alphaAnim.value),
                        radius = size.minDimension / 2
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "Logo",
                    modifier = Modifier.size(100.dp),
                    tint = Color.Yellow
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "MINI UBER",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 8.sp,
                style = MaterialTheme.typography.headlineLarge
            )
            
            Text(
                text = "Your ride, simplified.",
                color = Color.Gray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        
        // Bottom loading bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 50.dp)
                .width(200.dp)
                .height(4.dp)
                .background(Color.Gray.copy(alpha = 0.2f))
        ) {
            val progressWidth = animateFloatAsState(
                targetValue = if (startAnimation) 1f else 0f,
                animationSpec = tween(durationMillis = 2800, easing = LinearOutSlowInEasing),
                label = "progress"
            )
            
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progressWidth.value)
                    .background(Color.Yellow)
            )
        }
    }
}
