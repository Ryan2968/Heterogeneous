package com.cixiidae.heterogeneous.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cixiidae.heterogeneous.navigation.Screen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Data class to hold the random offset for each button's animation
private data class AnimationOffsets(val x: Dp, val y: Dp)

@Composable
fun HomeScreen(navController: NavController) {
    // State to trigger the entrance animations
    var animate by remember { mutableStateOf(false) }
    // State to track which button was clicked to trigger the exit animations
    var clickedButtonIndex by remember { mutableStateOf<Int?>(null) }
    val coroutineScope = rememberCoroutineScope()

    // This will trigger the entrance animation once the screen is composed
    LaunchedEffect(Unit) {
        animate = true
    }

    val buttons = listOf(
        "Find Cameras" to Screen.CameraFinder.route,
        "Calibrate" to Screen.Calibration.route,
        "Homogenize" to Screen.Homogenization.route,
        "Rectify" to Screen.Rectification.route,
        "Disparity Map" to Screen.Disparity.route
    )

    // Generate and remember a random off-screen position for each button from any angle
    val randomOffsets = remember {
        buttons.map {
            val angle = Random.nextDouble(0.0, 2 * Math.PI)
            val radius = 1000.dp // A distance far enough to be off-screen
            val xOffset = (radius.value * cos(angle)).dp
            val yOffset = (radius.value * sin(angle)).dp
            AnimationOffsets(xOffset, yOffset)
        }
    }

    val isExiting = clickedButtonIndex != null

    // Animate the alpha for the title text
    val titleAlpha by animateFloatAsState(
        targetValue = if (isExiting) 0f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "titleAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Chapman Automation",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.alpha(titleAlpha)
        )

        Spacer(modifier = Modifier.height(32.dp))

        buttons.forEachIndexed { index, (text, route) ->
            val initialOffsets = randomOffsets[index]
            val isClickedButton = clickedButtonIndex == index

            // Determine the target offsets for the animation
            // If exiting, non-clicked buttons fly away. The clicked button stays put.
            val targetOffsetX = when {
                isExiting && !isClickedButton -> initialOffsets.x
                animate -> 0.dp
                else -> initialOffsets.x
            }
            val targetOffsetY = when {
                isExiting && !isClickedButton -> initialOffsets.y
                animate -> 0.dp
                else -> initialOffsets.y
            }

            // Animate the horizontal offset (X position)
            val animatedOffsetX by animateDpAsState(
                targetValue = targetOffsetX,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 100f),
                label = "offsetX"
            )

            // Animate the vertical offset (Y position)
            val animatedOffsetY by animateDpAsState(
                targetValue = targetOffsetY,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 100f),
                label = "offsetY"
            )

            // Animate the alpha (transparency). All buttons fade out on exit.
            val animatedAlpha by animateFloatAsState(
                targetValue = if (isExiting) 0f else if (animate) 1f else 0f,
                animationSpec = tween(durationMillis = 300),
                label = "alpha"
            )

            AppButton(
                modifier = Modifier
                    .offset(x = animatedOffsetX, y = animatedOffsetY)
                    .alpha(animatedAlpha),
                text = text,
                onClick = {
                    coroutineScope.launch {
                        clickedButtonIndex = index // Trigger the exit animations
                        delay(500L) // Wait for animations to complete
                        navController.navigate(route)
                        // Reset state after a delay if the user navigates back
                        delay(500)
                        clickedButtonIndex = null
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AppButton(modifier: Modifier = Modifier, text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.width(200.dp)
    ) {
        Text(text = text)
    }
}
