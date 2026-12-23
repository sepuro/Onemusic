package echo.music.iad1tya.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

val LocalAppleHazeState = compositionLocalOf<HazeState?> { null }

@Composable
fun applePlaceholderColor(): Color {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  return if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
}

@Composable
fun rememberAppleImageRequest(data: Any?): ImageRequest {
  val context = LocalContext.current
  return remember(context, data) {
    ImageRequest.Builder(context)
      .data(data)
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
  modifier: Modifier = Modifier,
) {
  val placeholderColor = applePlaceholderColor()
  val painter = remember(placeholderColor) { ColorPainter(placeholderColor) }
  AsyncImage(
    model = rememberAppleImageRequest(data),
    contentDescription = contentDescription,
    contentScale = ContentScale.Crop,
    placeholder = painter,
    error = painter,
    fallback = painter,
    modifier = modifier.clip(shape).background(placeholderColor),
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
  val isDark = pureBlack || MaterialTheme.colorScheme.background.luminance() < 0.5f
  val baseSurface =
    when {
      pureBlack -> Color.Black
      isDark -> Color(0xFF121214)
      else -> Color.White
    }
  val hazeStyle =
    remember(baseSurface, isDark) {
      HazeStyle(
        backgroundColor = baseSurface,
        tint = HazeTint(color = baseSurface.copy(alpha = if (isDark) 0.72f else 0.78f)),
        blurRadius = 24.dp,
        noiseFactor = 0.02f,
        fallbackTint = HazeTint(color = baseSurface.copy(alpha = if (isDark) 0.94f else 0.96f)),
      )
    }
  val barModifier =
    if (hazeState != null) {
      modifier.fillMaxWidth().hazeChild(state = hazeState, style = hazeStyle)
    } else {
      modifier.fillMaxWidth().background(baseSurface.copy(alpha = if (isDark) 0.94f else 0.96f))
    }

  Column(modifier = barModifier) {
    if (topHairline) {
      AppleHairlineDivider()
    }
    content()
    if (bottomHairline) {
      AppleHairlineDivider()
    }
  }
}

@Composable
fun AppleTopBar(
  title: String,
  onBackClick: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  showDivider: Boolean = true,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = if (onBackClick != null) 4.dp else 16.dp, end = 8.dp),
      ) {
        if (onBackClick != null) {
          IconButton(onClick = onBackClick) {
            Icon(
              painter = painterResource(R.drawable.arrow_back),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        actions()
      }
      if (showDivider) {
        AppleHairlineDivider()
      }
    }
  }
}
