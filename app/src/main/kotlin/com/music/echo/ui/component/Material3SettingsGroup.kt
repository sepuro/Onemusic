package echo.music.iad1tya.ui.component

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.nothing
import echo.music.iad1tya.ui.utils.scrollToOnHighlight

@Composable
fun Material3SettingsGroup(
  title: String? = null,
  compact: Boolean = false,
  scrollState: ScrollState? = null,
  items: List<Material3SettingsItem>,
) {
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  Column(modifier = Modifier.fillMaxWidth()) {
    title?.let {
      if (isNothing) {
        NothingSectionHeader(
          title = it,
          modifier =
            Modifier.padding(
              bottom = if (compact) 6.dp else 10.dp,
              top = if (compact) 4.dp else 8.dp,
              start = 4.dp,
              end = 4.dp,
            ),
        )
      } else {
        Text(
          text = it.uppercase(),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.8.sp,
            ),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 8.dp),
        )
      }
    }

    if (isNothing) {
      Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(tokens.cardRadius),
        colors = CardDefaults.cardColors(containerColor = tokens.surface1),
        border = BorderStroke(tokens.borderWidth, tokens.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          items.forEachIndexed { index, item ->
            Material3SettingsItemRow(item = item, compact = compact, scrollState = scrollState)
            if (index < items.lastIndex) {
              NothingDottedDivider(
                color = tokens.border,
                modifier = Modifier.padding(horizontal = if (compact) 14.dp else 20.dp),
              )
            }
          }
        }
      }
    } else {
      val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
      Surface(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow else Color.White,
        border =
          BorderStroke(
            0.5.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.70f),
          ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          items.forEachIndexed { index, item ->
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .background(
                    if (item.isHighlighted) MaterialTheme.colorScheme.surfaceVariant
                    else Color.Transparent,
                  ),
            ) {
              Material3SettingsItemRow(item = item, compact = compact, scrollState = scrollState)
            }
            if (index < items.lastIndex) {
              AppleHairlineDivider(startIndent = 64.dp)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun Material3SettingsItemRow(
  item: Material3SettingsItem,
  compact: Boolean = false,
  scrollState: ScrollState? = null,
) {
  val isNothing = MaterialTheme.isNothingTheme
  val haptics = LocalHapticFeedback.current
  val isInteractive = item.enabled && item.onClick != null
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (!isNothing && isInteractive && isPressed) 0.985f else 1f,
      animationSpec = spring(dampingRatio = 0.8f, stiffness = 480f),
      label = "settingsRowPressScale",
    )

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .defaultMinSize(minHeight = if (compact) 48.dp else 56.dp)
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clickable(
          interactionSource = interactionSource,
          indication = LocalIndication.current,
          enabled = isInteractive,
          onClick = {
            if (!isNothing) {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            item.onClick?.invoke()
          },
        )
        .then(
          if (scrollState != null) Modifier.scrollToOnHighlight(scrollState, item.isHighlighted)
          else Modifier,
        )
        .padding(
          horizontal = if (isNothing) (if (compact) 14.dp else 20.dp) else 14.dp,
          vertical = if (compact) 10.dp else if (isNothing) 16.dp else 12.dp,
        ),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (item.customIcon != null) {
      Box(
        modifier =
          Modifier.size(if (isNothing) (if (compact) 34.dp else 40.dp) else 36.dp)
            .clip(item.iconShape ?: RoundedCornerShape(if (isNothing) 12.dp else 10.dp)),
        contentAlignment = Alignment.Center,
      ) {
        item.customIcon.invoke()
      }
      Spacer(modifier = Modifier.width(if (isNothing) (if (compact) 14.dp else 20.dp) else 14.dp))
    } else
      item.icon?.let { icon ->
        val useTintedBox = !isNothing && item.tintIcon
        val boxSize = if (isNothing) (if (compact) 34.dp else 40.dp) else 36.dp
        val iconSize = if (isNothing) (if (compact) 20.dp else 24.dp) else 20.dp
        val iconShape = item.iconShape ?: RoundedCornerShape(if (isNothing) 12.dp else 10.dp)
        val iconTint =
          when {
            !item.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            useTintedBox -> MaterialTheme.colorScheme.primary
            item.isHighlighted -> MaterialTheme.colorScheme.onSurface
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
          }
        Box(
          modifier =
            Modifier.size(boxSize)
              .clip(iconShape)
              .then(
                if (useTintedBox) {
                  Modifier.background(
                    MaterialTheme.colorScheme.primary.copy(alpha = if (item.enabled) 0.12f else 0.05f),
                  )
                } else {
                  Modifier
                },
              ),
          contentAlignment = Alignment.Center,
        ) {
          if (item.showBadge) {
            BadgedBox(badge = { Badge(containerColor = MaterialTheme.colorScheme.error) }) {
              if (item.tintIcon) {
                Icon(
                  painter = icon,
                  contentDescription = null,
                  tint = iconTint,
                  modifier = Modifier.size(iconSize),
                )
              } else {
                Image(
                  painter = icon,
                  contentDescription = null,
                  modifier = Modifier.size(boxSize),
                  contentScale = ContentScale.Crop,
                )
              }
            }
          } else {
            if (item.tintIcon) {
              Icon(
                painter = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize),
              )
            } else {
              Image(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(boxSize),
                contentScale = ContentScale.Crop,
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(if (isNothing) (if (compact) 12.dp else 16.dp) else 14.dp))
      }

    Column(modifier = Modifier.weight(1f)) {
      ProvideTextStyle(
        MaterialTheme.typography.titleMedium.copy(
          color =
            if (!item.enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            else MaterialTheme.colorScheme.onSurface,
        ),
      ) {
        item.title()
      }

      item.description?.let { desc ->
        Spacer(modifier = Modifier.height(2.dp))
        ProvideTextStyle(
          MaterialTheme.typography.bodyMedium.copy(
            color =
              if (!item.enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
              else MaterialTheme.colorScheme.onSurfaceVariant,
          ),
        ) {
          desc()
        }
      }
    }

    if (item.trailingContent != null) {
      Spacer(modifier = Modifier.width(8.dp))
      item.trailingContent.invoke()
    } else if (!isNothing && item.onClick != null) {
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        painter = painterResource(R.drawable.navigate_next),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

data class Material3SettingsItem(
  val icon: Painter? = null,
  val customIcon: (@Composable () -> Unit)? = null,
  val title: @Composable () -> Unit,
  val description: (@Composable () -> Unit)? = null,
  val trailingContent: (@Composable () -> Unit)? = null,
  val showBadge: Boolean = false,
  val isHighlighted: Boolean = false,
  val tintIcon: Boolean = true,
  val iconShape: Shape? = null,
  val enabled: Boolean = true,
  val onClick: (() -> Unit)? = null,
)
