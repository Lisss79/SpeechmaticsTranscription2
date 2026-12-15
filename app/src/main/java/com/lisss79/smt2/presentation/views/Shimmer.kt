package com.lisss79.smt2.presentation.views

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

@Composable
fun Modifier.shimmer(
    backgroundColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    shimmerColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
) = composed {
    val shimmerColors = listOf(
        backgroundColor,
        shimmerColor,
        backgroundColor,
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f, // Анимация от 0 до 1 (прогресс)
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val density = LocalDensity.current
    val shimmerWidth = with(density) { 150.dp.toPx() }

    this.then(
        Modifier.drawWithContent {
            drawContent()

            // Реальная ширина элемента
            val elementWidth = size.width

            // Градиент проходит от начала элемента до конца
            // Начальная позиция: градиент слева от элемента
            // Конечная позиция: градиент справа от элемента
            val totalDistance = elementWidth + shimmerWidth
            val currentOffset = translateAnim.value * totalDistance - shimmerWidth

            val gradientStart = Offset(
                x = currentOffset,
                y = 0f
            )
            val gradientEnd = Offset(
                x = currentOffset + shimmerWidth,
                y = 0f
            )

            drawRect(
                brush = Brush.linearGradient(
                    colors = shimmerColors,
                    start = gradientStart,
                    end = gradientEnd
                ),
                size = size,
                topLeft = Offset.Zero
            )
        }
    )
}