package echo.music.iad1tya.ui.component

import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogWindowProvider
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.theme.AppleSecondaryText
import echo.music.iad1tya.ui.theme.isNothingTheme

val LocalAppleHazeState = compositionLocalOf<HazeState?> { null }

/** Standard shape for Liquid Glass bottom sheets. */
val liquidGlassSheetShape: Shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/** Standard shape for Liquid Glass dialogs. */
val liquidGlassDialogShape: Shape = RoundedCornerShape(28.dp)

/** Translucent surface color for sheets and dialogs hosted in separate Android windows. */
fun liquidGlassSheetContainerColor(isDark: Boolean): Color =
  if (isDark) Color(0xFF10141C).copy(alpha = 0.92f) else Color(0xFFF8FAFF).copy(alpha = 0.95f)

/** Theme-aware translucent surface color for sheets and dialogs. */
@Composable
fun liquidGlassSheetContainerColor(): Color =
  liquidGlassSheetContainerColor(MaterialTheme.colorScheme.surface.luminance() < 0.5f)

/** Translucent scrim color behind Liquid Glass sheets and dialogs. */
val liquidGlassScrimColor: Color = Color.Black.copy(alpha = 0.42f)

/** Translucent surface color for grouped cards inside sheets and settings screens. */
fun liquidGlassCardContainerColor(isDark: Boolean): Color =
  if (isDark) Color(0xFF151B24).copy(alpha = 0.84f) else Color(0xFFEDF2FB).copy(alpha = 0.90f)

/** Theme-aware translucent surface color for grouped cards and tiles. */
@Composable
fun liquidGlassCardContainerColor(): Color =
  liquidGlassCardContainerColor(MaterialTheme.colorScheme.surface.luminance() < 0.5f)

/** Specular vertical gradient rim for Liquid Glass surfaces. */
fun liquidGlassSpecularBorder(isDark: Boolean): Brush =
  if (isDark) {
    Brush.verticalGradient(
      0f to Color.White.copy(alpha = 0.32f),
      0.5f to Color.White.copy(alpha = 0.04f),
      1f to Color(0xFF93C5FD).copy(alpha = 0.16f),
    )
  } else {
    Brush.verticalGradient(
      0f to Color.White.copy(alpha = 0.85f),
      0.5f to Color(0xFF0A66FF).copy(alpha = 0.06f),
      1f to Color.White.copy(alpha = 0.45f),
    )
  }

/**
 * Reusable Liquid Glass modifier powered by Haze 1.0.2 live blur when hosted in the same window
 * as [hazeState], falling back gracefully to translucent surface fill inside separate dialog/sheet
 * windows or Nothing theme.
 */
@Composable
fun Modifier.liquidGlass(
  shape: Shape = CircleShape,
  hazeState: HazeState? = LocalAppleHazeState.current,
  isDark: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
  blurRadius: Dp = 26.dp,
  lightFillAlpha: Float = 0.65f,
  darkFillAlpha: Float = 0.55f,
  borderWidth: Dp = 0.75.dp,
  shadowElevation: Dp = 10.dp,
): Modifier {
  val inSeparateWindow = LocalView.current.parent is DialogWindowProvider
  val isNothing = MaterialTheme.isNothingTheme
  val baseColor = if (isDark) Color(0xFF10141C) else Color.White
  val fillAlpha = if (isDark) darkFillAlpha else lightFillAlpha
  val fallbackAlpha = if (isDark) 0.90f else 0.93f
  val borderBrush = remember(isDark) { liquidGlassSpecularBorder(isDark) }

  val shadowMod =
    if (shadowElevation > 0.dp) {
      this.shadow(
        elevation = shadowElevation,
        shape = shape,
        clip = false,
        ambientColor = Color.Black.copy(alpha = if (isDark) 0.38f else 0.12f),
        spotColor = Color.Black.copy(alpha = if (isDark) 0.48f else 0.16f),
      )
    } else {
      this
    }

  val surfaceMod =
    if (hazeState != null && !inSeparateWindow && !isNothing) {
      val hazeStyle =
        remember(baseColor, fillAlpha, fallbackAlpha, blurRadius) {
          HazeStyle(
            backgroundColor = baseColor,
            tint = HazeTint(color = baseColor.copy(alpha = fillAlpha)),
            blurRadius = blurRadius,
            noiseFactor = 0.02f,
            fallbackTint = HazeTint(color = baseColor.copy(alpha = fallbackAlpha)),
          )
        }
      shadowMod.clip(shape).hazeChild(state = hazeState, style = hazeStyle)
    } else {
      shadowMod.clip(shape).background(baseColor.copy(alpha = fallbackAlpha), shape)
    }

  return if (borderWidth > 0.dp) {
    surfaceMod.border(width = borderWidth, brush = borderBrush, shape = shape)
  } else {
    surfaceMod
  }
}

/**
 * Applies native Android 12+ (API 31+) window behind/background blur on Dialogs and
 * ModalBottomSheets hosted in a [DialogWindowProvider].
 */
@Composable
fun ApplyLiquidGlassWindowBlur(
  blurBehindRadius: Dp = 24.dp,
  backgroundBlurRadius: Dp = 28.dp,
) {
  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
  val view = LocalView.current
  val density = LocalDensity.current
  val behindPx = with(density) { blurBehindRadius.roundToPx() }
  val bgPx = with(density) { backgroundBlurRadius.roundToPx() }

  DisposableEffect(view, behindPx, bgPx) {
    val window = (view.parent as? DialogWindowProvider)?.window
    val prevBlurBehind =
      if (window != null) {
        runCatching { window.attributes.blurBehindRadius }.getOrDefault(0)
      } else 0
    val hadBlurFlag =
      if (window != null) {
        (window.attributes.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0
      } else false

    if (window != null) {
      runCatching {
        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        window.attributes =
          window.attributes.apply {
            this.blurBehindRadius = behindPx
          }
        window.setBackgroundBlurRadius(bgPx)
      }.getOrNull()
    }

    onDispose {
      if (window != null) {
        runCatching {
          window.setBackgroundBlurRadius(0)
          window.attributes =
            window.attributes.apply {
              this.blurBehindRadius = prevBlurBehind
            }
          if (!hadBlurFlag) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
          }
        }.getOrNull()
      }
    }
  }
}

/** Minimalist capsule drag handle matching iOS 26 Liquid Glass sheets. */
@Composable
fun LiquidGlassDragHandle(modifier: Modifier = Modifier) {
  Box(
    modifier =
      modifier
        .padding(top = 10.dp, bottom = 10.dp)
        .size(width = 36.dp, height = 4.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)),
  )
}

/** Circular Liquid Glass icon button with spring press feedback and tactile haptics. */
@Composable
fun LiquidGlassCircleButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 36.dp,
  touchTargetSize: Dp = 44.dp,
  enabled: Boolean = true,
  shadowElevation: Dp = 6.dp,
  isDark: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
  content: @Composable BoxScope.() -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.90f else 1f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
      label = "glassCircleBtnScale",
    )

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .size(touchTargetSize)
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          enabled = enabled,
          role = Role.Button,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
          },
        ),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier
          .size(size)
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
            alpha = if (enabled) 1f else 0.45f
          }
          .liquidGlass(
            shape = CircleShape,
            isDark = isDark,
            shadowElevation = shadowElevation,
          ),
      content = content,
    )
  }
}

@Composable
fun applePlaceholderColor(): Color {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  return if (isDark) Color(0xFF151B24) else Color(0xFFEDF2FB)
}

@Composable
fun rememberAppleImageRequest(data: Any?, sizePx: Int? = null): ImageRequest {
  val context = LocalContext.current
  return remember(context, data, sizePx) {
    ImageRequest.Builder(context)
      .data(data)
      .apply {
        if (sizePx != null && sizePx > 0) {
          size(sizePx, sizePx)
        }
      }
      .crossfade(300)
      .memoryCachePolicy(CachePolicy.ENABLED)
      .diskCachePolicy(CachePolicy.ENABLED)
      .networkCachePolicy(CachePolicy.ENABLED)
      .build()
  }
}

@Composable
fun AppleArtworkImage(
  data: Any?,
  contentDescription: String? = null,
  shape: Shape = RoundedCornerShape(8.dp),
  sizePx: Int? = null,
  modifier: Modifier = Modifier,
) {
  val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
  val outlineColor =
    if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)
  val placeholderColor = applePlaceholderColor()
  val painter = remember(placeholderColor) { ColorPainter(placeholderColor) }
  AsyncImage(
    model = rememberAppleImageRequest(data, sizePx),
    contentDescription = contentDescription,
    contentScale = ContentScale.Crop,
    placeholder = painter,
    error = painter,
    fallback = painter,
    modifier =
      modifier
        .clip(shape)
        .background(placeholderColor)
        .border(width = 0.5.dp, color = outlineColor, shape = shape),
  )
}

@Composable
fun AppleHairlineDivider(
  modifier: Modifier = Modifier,
  startIndent: Dp = 0.dp,
) {
  HorizontalDivider(
    modifier = modifier.padding(start = startIndent),
    thickness = 0.5.dp,
    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
  )
}

@Composable
fun AppleSectionHeader(
  title: String,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
  ) {
    Text(
      text = title,
      style =
        MaterialTheme.typography.headlineSmall.copy(
          fontSize = 22.sp,
          lineHeight = 28.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-0.3).sp,
        ),
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f, fill = false),
    )
    if (onClick != null) {
      Icon(
        painter = painterResource(R.drawable.navigate_next),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun AppleListItem(
  title: String,
  subtitle: String? = null,
  artworkModel: Any? = null,
  onClick: () -> Unit,
  onMoreClick: (() -> Unit)? = null,
  showDivider: Boolean = true,
  dividerStartIndent: Dp = 76.dp,
  leadingContent: (@Composable () -> Unit)? = null,
  trailingContent: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier =
        Modifier
          .fillMaxWidth()
          .clickable(onClick = onClick)
          .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      if (leadingContent != null) {
        leadingContent()
      } else if (artworkModel != null) {
        AppleArtworkImage(
          data = artworkModel,
          shape = RoundedCornerShape(8.dp),
          sizePx = 192,
          modifier = Modifier.size(48.dp),
        )
      }

      Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrEmpty()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = AppleSecondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      trailingContent?.invoke()

      if (onMoreClick != null) {
        IconButton(
          onClick = onMoreClick,
          modifier = Modifier.size(36.dp),
        ) {
          Icon(
            painter = painterResource(R.drawable.more_horiz),
            contentDescription = stringResource(R.string.more_options),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
    if (showDivider) {
      AppleHairlineDivider(startIndent = dividerStartIndent)
    }
  }
}

@Composable
fun AppleTranslucentBarContainer(
  modifier: Modifier = Modifier,
  topHairline: Boolean = true,
  bottomHairline: Boolean = false,
  pureBlack: Boolean = false,
  content: @Composable ColumnScope.() -> Unit,
) {
  val hazeState = LocalAppleHazeState.current
  val inSeparateWindow = LocalView.current.parent is DialogWindowProvider
  val isDark = pureBlack || MaterialTheme.colorScheme.background.luminance() < 0.5f
  val baseSurface =
    when {
      pureBlack -> Color.Black
      isDark -> Color(0xFF0A0C10)
      else -> Color(0xFFF8FAFF)
    }
  val hazeStyle =
    remember(baseSurface, isDark) {
      HazeStyle(
        backgroundColor = baseSurface,
        tint = HazeTint(color = baseSurface.copy(alpha = if (isDark) 0.62f else 0.72f)),
        blurRadius = 24.dp,
        noiseFactor = 0.02f,
        fallbackTint = HazeTint(color = baseSurface.copy(alpha = if (isDark) 0.92f else 0.95f)),
      )
    }
  val barModifier =
    if (hazeState != null && !inSeparateWindow && !MaterialTheme.isNothingTheme) {
      modifier.fillMaxWidth().hazeChild(state = hazeState, style = hazeStyle)
    } else {
      modifier.fillMaxWidth().background(baseSurface.copy(alpha = if (isDark) 0.92f else 0.95f))
    }

  Column(modifier = barModifier) {
    if (topHairline) {
      AppleHairlineDivider()
    }
    CompositionLocalProvider(LocalAppleHazeState provides null) {
      content()
    }
    if (bottomHairline) {
      AppleHairlineDivider()
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppleTopBar(
  title: String,
  onBackClick: (() -> Unit)? = null,
  onBackLongClick: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  showDivider: Boolean = true,
  modifier: Modifier = Modifier,
) {
  AppleTranslucentBarContainer(
    topHairline = false,
    bottomHairline = showDivider,
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier =
        Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .height(56.dp)
          .padding(start = if (onBackClick != null) 4.dp else 16.dp, end = 8.dp),
    ) {
      if (onBackClick != null) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .size(48.dp)
              .clip(CircleShape)
              .combinedClickable(
                onClick = onBackClick,
                onLongClick = onBackLongClick,
              ),
        ) {
          Icon(
            painter = painterResource(R.drawable.arrow_back),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(end = 8.dp),
      )
      actions()
    }
  }
}
