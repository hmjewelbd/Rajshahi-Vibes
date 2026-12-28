package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.components.RajshahiImage
import com.example.ui.theme.AccentGold
import com.example.ui.theme.PrimaryEmerald
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun WelcomeStartScreen(
    language: AppLanguage,
    isDarkTheme: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onEnterApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 42.dp.toPx() }
    var triggered by remember { mutableStateOf(false) }

    fun openMainApp() {
        if (!triggered) {
            triggered = true
            onEnterApp()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "welcome_hint")
    val floatOffsetPx by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = with(density) { -8.dp.toPx() },
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_float"
    )
    val hintAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_alpha"
    )

    val accessDesc = if (language == AppLanguage.BN) {
        "মূল অ্যাপ খুলতে যেকোনো স্থানে ট্যাপ বা সোয়াইপ করুন"
    } else {
        "Tap or swipe anywhere to enter the app"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                contentDescription = accessDesc
                role = Role.Button
            }
            .pointerInput(Unit) {
                detectTapGestures { openMainApp() }
            }
            .pointerInput(swipeThresholdPx) {
                var totalX = 0f
                var totalY = 0f
                detectDragGestures(
                    onDragStart = {
                        totalX = 0f
                        totalY = 0f
                    },
                    onDragEnd = {
                        totalX = 0f
                        totalY = 0f
                    },
                    onDragCancel = {
                        totalX = 0f
                        totalY = 0f
                    },
                    onDrag = { _, dragAmount ->
                        totalX += dragAmount.x
                        totalY += dragAmount.y
                        if (hypot(totalX, totalY) >= swipeThresholdPx) {
                            openMainApp()
                        }
                    }
                )
            }
            .testTag("welcome_start_screen")
    ) {
        RajshahiImage(
            drawableRes = R.drawable.img_padma_hero,
            contentDescription = "Rajshahi Padma Riverfront",
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF07281D).copy(alpha = 0.55f),
                            Color(0xFF0A3224).copy(alpha = 0.72f),
                            if (isDarkTheme) Color(0xFF09120F).copy(alpha = 0.96f)
                            else Color(0xFF0C3B2B).copy(alpha = 0.94f)
                        )
                    )
                )
        )

        // Top controls: Day/Night + Language (consume their own taps cleanly)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("welcome_theme_toggle")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (language == AppLanguage.BN) "ডে/নাইট মোড" else "Day/Night mode",
                    tint = AccentGold
                )
            }
            Spacer(Modifier.width(4.dp))
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("welcome_lang_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = AccentGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (language == AppLanguage.BN) "EN" else "বাংলা",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }

        // Bottom Brand Hero Stack (exact beloved look, no login/Google option)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(84.dp),
                shape = RoundedCornerShape(24.dp),
                color = PrimaryEmerald,
                border = BorderStroke(2.dp, AccentGold)
            ) {
                RajshahiImage(
                    drawableRes = R.drawable.ic_rajshahi_logo,
                    contentDescription = "Rajshahi Vibes",
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = if (language == AppLanguage.BN) "রাজশাহী ভাইবস" else "Rajshahi Vibes",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (language == AppLanguage.BN)
                    "আবিষ্কার করুন। ঘুরে দেখুন। উপভোগ করুন রাজশাহী।"
                else
                    "Discover. Explore. Enjoy Rajshahi.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            // Subtle tap / swipe anywhere prompt
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardDoubleArrowUp,
                    contentDescription = null,
                    tint = AccentGold.copy(alpha = hintAlpha),
                    modifier = Modifier
                        .size(28.dp)
                        .offset { IntOffset(0, floatOffsetPx.roundToInt()) }
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = if (language == AppLanguage.BN)
                            "শুরু করতে যেকোনো স্থানে ট্যাপ বা সোয়াইপ করুন"
                        else
                            "Tap or swipe anywhere to explore",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.95f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
