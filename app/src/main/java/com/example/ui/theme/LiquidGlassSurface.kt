package com.example.ui.theme

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.model.IconShapeStyle
import com.example.model.IconTintMode
import com.example.model.InstalledApp

/**
 * Authentic iOS 26 Liquid Glass surface container with translucent tinted backdrop,
 * top lens caustic highlight, and diagonal specular refractive rim border.
 */
@Composable
fun LiquidGlassSurface(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(26.dp),
  elevation: Dp = 14.dp,
  intensityMultiplier: Float = 1f,
  content: @Composable BoxScope.() -> Unit,
) {
  val palette = LocalGlassPalette.current
  val config = LocalGlassConfig.current

  val topAlpha = (palette.glassFillTop.alpha * intensityMultiplier).coerceIn(0.08f, 0.88f)
  val bottomAlpha = (palette.glassFillBottom.alpha * intensityMultiplier).coerceIn(0.08f, 0.85f)

  val backgroundBrush =
    Brush.linearGradient(
      colors =
        listOf(
          palette.glassFillTop.copy(alpha = topAlpha),
          palette.glassOverlayTint,
          palette.glassFillBottom.copy(alpha = bottomAlpha),
        ),
      start = Offset.Zero,
      end = Offset(600f, 900f),
    )

  val rimBrush =
    if (config.specularRimGlow) {
      Brush.linearGradient(
        colors =
          listOf(
            palette.specularRimStart,
            palette.specularRimMid,
            palette.specularRimEnd,
          ),
        start = Offset.Zero,
        end = Offset(500f, 500f),
      )
    } else {
      Brush.linearGradient(
        colors =
          listOf(
            Color.White.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.10f),
          )
      )
    }

  Box(
    modifier =
      modifier
        .shadow(
          elevation = elevation,
          shape = shape,
          ambientColor = palette.dominantTint.copy(alpha = 0.28f),
          spotColor = Color.Black.copy(alpha = 0.36f),
        )
        .clip(shape)
        .background(backgroundBrush)
        .drawBehind {
          drawRect(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = if (palette.isLightSurface) 0.38f else 0.18f),
                    Color.Transparent,
                  ),
                startY = 0f,
                endY = size.height * 0.44f,
              )
          )
        }
        .border(BorderStroke(1.25.dp, rimBrush), shape),
    content = content,
  )
}

@Composable
fun LiquidGlassPill(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.94f else 1f,
      animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
      label = "pillScale",
    )

  LiquidGlassSurface(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .then(
          if (onClick != null) {
            Modifier.clickable(
              interactionSource = interactionSource,
              indication = null,
              onClick = onClick,
            )
          } else {
            Modifier
          }
        ),
    shape = CircleShape,
    elevation = 10.dp,
    content = content,
  )
}

fun iconShapeForStyle(style: IconShapeStyle): Shape =
  when (style) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(28)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.ROUNDED -> RoundedCornerShape(18)
  }

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun LiquidAppTile(
  app: InstalledApp,
  isEditMode: Boolean,
  showLabel: Boolean,
  badgeCount: Int = 0,
  iconSize: Dp = 58.dp,
  itemSeed: Long = 0L,
  onLaunch: () -> Unit,
  onLongPress: () -> Unit,
  onRemoveClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val palette = LocalGlassPalette.current
  val config = LocalGlassConfig.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.87f else 1f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 460f),
      label = "iconPressScale",
    )

  val jiggleTransition = rememberInfiniteTransition(label = "jiggle")
  val jiggleAngle by
    jiggleTransition.animateFloat(
      initialValue = -2.2f,
      targetValue = 2.2f,
      animationSpec =
        infiniteRepeatable(
          animation =
            tween(
              durationMillis = 150 + ((itemSeed % 4) * 14).toInt(),
              easing = FastOutSlowInEasing,
            ),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "jiggleAngle",
    )

  val shape = iconShapeForStyle(config.iconShapeStyle)

  Column(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
          rotationZ = if (isEditMode) jiggleAngle else 0f
        }
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = {
            if (!isEditMode) {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onLaunch()
            } else {
              onLongPress()
            }
          },
          onLongClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongPress()
          },
        ),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(contentAlignment = Alignment.TopEnd) {
      LiquidIconBadge(
        drawable = app.icon,
        contentDescription = app.label,
        shape = shape,
        size = iconSize,
        tintMode = config.iconTintMode,
        accentColor = palette.accentColor,
        isLightSurface = palette.isLightSurface,
        specularGlow = config.specularRimGlow,
      )

      // Notification badge when not in edit mode
      androidx.compose.animation.AnimatedVisibility(
        visible = !isEditMode && badgeCount > 0,
        enter = scaleIn(spring(dampingRatio = 0.65f)) + fadeIn(),
        exit = scaleOut() + fadeOut(),
        modifier = Modifier.offset(x = 6.dp, y = (-5).dp),
      ) {
        Box(
          modifier =
            Modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
              .clip(CircleShape)
              .background(Color(0xF5FFFFFF))
              .border(1.dp, Color.White, CircleShape)
              .padding(horizontal = 5.dp, vertical = 1.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (badgeCount > 99) "99+" else badgeCount.toString(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
            maxLines = 1,
          )
        }
      }

      if (isEditMode && onRemoveClick != null) {
        Box(
          modifier =
            Modifier.offset(x = 5.dp, y = (-5).dp)
              .size(22.dp)
              .clip(CircleShape)
              .background(Color(0xEE1E293B))
              .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
              .clickable(onClick = onRemoveClick)
              .testTag("remove_item_${app.packageName}"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Remove,
            contentDescription = stringResource(R.string.menu_remove_from_home),
            tint = Color.White,
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }

    if (showLabel) {
      Spacer(modifier = Modifier.height(5.dp))
      Text(
        text = app.label,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
      )
    }
  }
}

@Composable
fun LiquidIconBadge(
  drawable: Drawable?,
  contentDescription: String,
  shape: Shape,
  size: Dp,
  tintMode: IconTintMode,
  accentColor: Color,
  isLightSurface: Boolean,
  specularGlow: Boolean,
  modifier: Modifier = Modifier,
) {
  val iconFilter =
    remember(tintMode) {
      when (tintMode) {
        IconTintMode.ORIGINAL -> null
        IconTintMode.LIQUID_GLASS -> {
          // Desaturate and lift luminance for translucent crystalline glass icon silhouette
          val matrix =
            ColorMatrix().apply {
              setToSaturation(0.14f)
              val scale = 1.18f
              val translate = 26f
              timesAssign(
                ColorMatrix(
                  floatArrayOf(
                    scale, 0f, 0f, 0f, translate,
                    0f, scale, 0f, 0f, translate,
                    0f, 0f, scale, 0f, translate,
                    0f, 0f, 0f, 0.92f, 0f,
                  )
                )
              )
            }
          ColorFilter.colorMatrix(matrix)
        }
        IconTintMode.TINTED -> {
          val matrix = ColorMatrix().apply { setToSaturation(0.08f) }
          ColorFilter.colorMatrix(matrix)
        }
      }
    }

  val containerBrush =
    when (tintMode) {
      IconTintMode.ORIGINAL ->
        Brush.linearGradient(
          colors = listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.04f))
        )
      IconTintMode.LIQUID_GLASS ->
        Brush.linearGradient(
          colors =
            listOf(
              Color.White.copy(alpha = if (isLightSurface) 0.56f else 0.34f),
              accentColor.copy(alpha = 0.16f),
              Color.White.copy(alpha = if (isLightSurface) 0.24f else 0.12f),
            ),
          start = Offset.Zero,
          end = Offset(180f, 180f),
        )
      IconTintMode.TINTED ->
        Brush.linearGradient(
          colors =
            listOf(
              accentColor.copy(alpha = 0.48f),
              Color(0xFF0F172A).copy(alpha = 0.62f),
            )
        )
    }

  val rimBrush =
    if (specularGlow) {
      Brush.linearGradient(
        colors =
          listOf(
            Color.White.copy(alpha = 0.88f),
            Color.White.copy(alpha = 0.24f),
            accentColor.copy(alpha = 0.68f),
          ),
        start = Offset.Zero,
        end = Offset(160f, 160f),
      )
    } else {
      Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.14f))
      )
    }

  Box(
    modifier =
      modifier
        .size(size)
        .shadow(
          elevation = 10.dp,
          shape = shape,
          ambientColor = accentColor.copy(alpha = 0.28f),
          spotColor = Color.Black.copy(alpha = 0.38f),
        )
        .clip(shape)
        .background(containerBrush)
        .border(BorderStroke(1.25.dp, rimBrush), shape),
    contentAlignment = Alignment.Center,
  ) {
    if (drawable != null) {
      Image(
        painter = rememberAsyncImagePainter(model = drawable),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        colorFilter = iconFilter,
        modifier =
          Modifier.fillMaxSize()
            .then(
              if (tintMode == IconTintMode.ORIGINAL) Modifier
              else Modifier.padding(5.dp).clip(shape)
            ),
      )
    }

    if (tintMode == IconTintMode.TINTED) {
      Box(modifier = Modifier.fillMaxSize().background(accentColor.copy(alpha = 0.26f)))
    }

    // Crystalline iOS 26 top-left glass caustic reflection
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.radialGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = if (tintMode == IconTintMode.ORIGINAL) 0.20f else 0.34f),
                  Color.Transparent,
                ),
              center = Offset(18f, 14f),
              radius = 120f,
            )
          )
    )
  }
}
