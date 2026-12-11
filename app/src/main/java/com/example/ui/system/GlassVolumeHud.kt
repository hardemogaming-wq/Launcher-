package com.example.ui.system

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette

@Composable
fun GlassVolumeHud(
  visible: Boolean,
  volumeFraction: Float,
  onVolumeChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalGlassPalette.current
  val animatedFraction by
    animateFloatAsState(
      targetValue = volumeFraction.coerceIn(0f, 1f),
      animationSpec = spring(dampingRatio = 0.76f, stiffness = 420f),
      label = "volumeHudFraction",
    )

  AnimatedVisibility(
    visible = visible,
    enter =
      slideInHorizontally(spring(dampingRatio = 0.72f)) { it } +
        scaleIn(initialScale = 0.86f) +
        fadeIn(),
    exit = slideOutHorizontally { it } + scaleOut(targetScale = 0.9f) + fadeOut(),
    modifier = modifier,
  ) {
    LiquidGlassSurface(
      modifier =
        Modifier.width(58.dp)
          .height(210.dp)
          .pointerInput(Unit) {
            detectVerticalDragGestures { change, dragAmount ->
              change.consume()
              val delta = -dragAmount / size.height.toFloat()
              onVolumeChange((volumeFraction + delta).coerceIn(0f, 1f))
            }
          }
          .testTag("glass_volume_hud"),
      shape = RoundedCornerShape(30.dp),
      elevation = 20.dp,
      intensityMultiplier = 1.2f,
    ) {
      Box(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
        // Liquid Fill Level rising smoothly from the bottom
        Box(
          modifier =
            Modifier.align(Alignment.BottomCenter)
              .fillMaxWidth()
              .fillMaxHeight(animatedFraction.coerceAtLeast(0.04f))
              .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.White.copy(alpha = 0.88f),
                      palette.accentColor.copy(alpha = 0.65f),
                    )
                )
              )
        )

        Column(
          modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(vertical = 14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "${(animatedFraction * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (animatedFraction > 0.86f) Color(0xFF0F172A) else palette.contentPrimary,
          )

          Icon(
            imageVector =
              when {
                animatedFraction <= 0.02f -> Icons.AutoMirrored.Rounded.VolumeOff
                animatedFraction < 0.45f -> Icons.AutoMirrored.Rounded.VolumeDown
                else -> Icons.AutoMirrored.Rounded.VolumeUp
              },
            contentDescription = null,
            tint = if (animatedFraction > 0.24f) Color(0xFF0F172A) else palette.contentPrimary,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}
