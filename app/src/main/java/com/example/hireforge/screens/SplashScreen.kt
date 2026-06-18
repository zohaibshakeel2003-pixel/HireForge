package com.example.hireforge.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.hireforge.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.format.TextStyle

@Composable
fun SplashScreen(navController: NavController) {
    // Animation States
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    // Animation Logic
    LaunchedEffect(key1 = true) {
        // Logo ko 0.7 seconds mein scale aur fade-in karna
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = overshootInterpolation(2f) // Thora sa bounce effect
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(1000)
            )
        }

        delay(3500L) // Total delay 3.5 seconds
        navController.navigate("login") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer(
                scaleX = scale.value,
                scaleY = scale.value,
                alpha = alpha.value
            )
        ) {
            // Logo
            Image(
                painter = painterResource(id = R.drawable.hireforge_logo),
                contentDescription = "Logo",
                modifier = Modifier.size(160.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // App Name with Teal Color
            Text(
                text = "HireForge",
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = 35.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF2C8E88),
                    letterSpacing = 1.sp
                )
            )

            Text(
                text = "Connect • Apply • Achieve",
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = 14.sp,
                    color = Color.Gray.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp
                )
            )
        }
    }
}

// Bounce effect ke liye helper function
private fun overshootInterpolation(tension: Float): AnimationSpec<Float> {
    // FIX 2: `tween` ka istemal karein aur Easing logic pass karein
    return tween(
        durationMillis = 700, // Animation ki speed (milliseconds mein)
        easing = Easing { fraction ->
            // Yeh formula overshoot effect paida karta hai
            val t = fraction - 1.0f
            t * t * ((tension + 1) * t + tension) + 1.0f
        }
    )
}

// SplashScreen composable ke baad, file ke end mein yeh code paste karein

 private class WaypointsEasing(private val points: List<Float>) :
    Easing {
    override fun transform(fraction: Float): Float {
        var i = 0
        while (i < points.size && points[i] < fraction) {
            i++
        }
        if (i == 0) return 0f
        if (i == points.size) return 1f

        val t = (fraction - points[i - 1]) / (points[i] - points[i - 1])
        return t * t * (3 - 2 * t) // SmoothStep
    }
}
