package echo.music.iad1tya.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.screens.Screens
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Immutable private data class NavItemState(val isSelected: Boolean, val iconRes: Int)

@Stable
fun isRouteSelected(
  currentRoute: String?,
  screenRoute: String,
  navigationItems: List<Screens>,
): Boolean {
  if (currentRoute == null) return false
  if (currentRoute == screenRoute) return true
  return navigationItems.any { it.route == screenRoute } && currentRoute.startsWith("$screenRoute/")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationRail(
  navigationItems: List<Screens>,
  currentRoute: String?,
  onItemClick: (Screens, Boolean) -> Unit,
  modifier: Modifier = Modifier,
  pureBlack: Boolean = false,
  onSearchLongClick: (() -> Unit)? = null,
  onMusicRecognitionClick: (() -> Unit)? = null,
  musicRecognitionContentDescription: String = "",
  onMusicFlowClick: (() -> Unit)? = null,
  musicFlowIconRes: Int? = R.drawable.swipe_vertical,
  musicFlowContentDescription: String = "",
  onShuffleClick: (() -> Unit)? = null,
  shuffleEnabled: Boolean = false,
  shuffleIconRes: Int? = null,
  shuffleContentDescription: String = "",
  onAiHubClick: (() -> Unit)? = null,
  aiHubIconRes: Int? = null,
  aiHubContentDescription: String = "",
) {
  val containerColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainer
  val haptics = LocalHapticFeedback.current
  val viewConfiguration = LocalViewConfiguration.current
  var showMoreOptionsSheet by rememberSaveable { mutableStateOf(false) }
  val hasMoreOptions =
    onMusicFlowClick != null ||
      (onShuffleClick != null && shuffleIconRes != null) ||
      onAiHubClick != null ||
      onMusicRecognitionClick != null

  NavigationRail(modifier = modifier, containerColor = containerColor) {
    Spacer(modifier = Modifier.weight(1f))

    navigationItems.forEach { screen ->
      val isSelected =
        remember(currentRoute, screen.route) {
          isRouteSelected(currentRoute, screen.route, navigationItems)
        }
      val iconRes =
        remember(isSelected, screen) {
          if (isSelected) screen.iconIdActive else screen.iconIdInactive
        }

      val isSearchItem = screen == Screens.Search && onSearchLongClick != null
      val interactionSource = remember { MutableInteractionSource() }

      if (isSearchItem) {
        LaunchedEffect(interactionSource) {
          var isLongClick = false
          interactionSource.interactions.collectLatest { interaction ->
            when (interaction) {
              is PressInteraction.Press -> {
                isLongClick = false
                delay(viewConfiguration.longPressTimeoutMillis)
                isLongClick = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onSearchLongClick.invoke()
              }
              is PressInteraction.Release -> {
                if (!isLongClick) {
                  onItemClick(screen, isSelected)
                }
              }
              is PressInteraction.Cancel -> {
                isLongClick = false
              }
            }
          }
        }
      }

      NavigationRailItem(
        selected = isSelected,
        onClick = {
          if (!isSearchItem) {
            onItemClick(screen, isSelected)
          }
        },
        interactionSource = interactionSource,
        icon = {
          Icon(
            painter = painterResource(id = iconRes),
            contentDescription = stringResource(screen.titleId),
          )
        },
      )
    }

    if (hasMoreOptions) {
      NavigationRailItem(
        selected = false,
        onClick = { showMoreOptionsSheet = true },
        icon = {
          Icon(
            painter = painterResource(id = R.drawable.more_horiz),
            contentDescription = stringResource(R.string.more_label),
          )
        },
      )
    }

    Spacer(modifier = Modifier.weight(1f))
  }

  if (hasMoreOptions && showMoreOptionsSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showMoreOptionsSheet = false },
      sheetState = sheetState,
      dragHandle = { BottomSheetDefaults.DragHandle() },
      containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.more_options),
          style =
            MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.5.sp,
            ),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )

        Material3SettingsGroup(
          items =
            buildList {
              if (onMusicFlowClick != null && musicFlowIconRes != null) {
                add(
                  Material3SettingsItem(
                    title = {
                      Text(
                        if (musicFlowContentDescription.isNotEmpty()) musicFlowContentDescription
                        else stringResource(R.string.music_flow),
                      )
                    },
                    icon = painterResource(musicFlowIconRes),
                    onClick = {
                      showMoreOptionsSheet = false
                      onMusicFlowClick()
                    },
                  ),
                )
              }

              if (onAiHubClick != null && aiHubIconRes != null) {
                add(
                  Material3SettingsItem(
                    title = { Text(aiHubContentDescription) },
                    icon = painterResource(aiHubIconRes),
                    onClick = {
                      showMoreOptionsSheet = false
                      onAiHubClick()
                    },
                  ),
                )
              }

              if (onMusicRecognitionClick != null) {
                add(
                  Material3SettingsItem(
                    title = {
                      Text(
                        musicRecognitionContentDescription.ifEmpty {
                          stringResource(R.string.recognition)
                        },
                      )
                    },
                    icon = painterResource(R.drawable.mic),
                    onClick = {
                      showMoreOptionsSheet = false
                      onMusicRecognitionClick()
                    },
                  ),
                )
              }

              if (onShuffleClick != null && shuffleIconRes != null) {
                add(
                  Material3SettingsItem(
                    title = { Text(shuffleContentDescription) },
                    icon = painterResource(shuffleIconRes),
                    trailingContent = {
                      EchoSwitch(checked = shuffleEnabled, onCheckedChange = { onShuffleClick() })
                    },
                    onClick = onShuffleClick,
                  ),
                )
              }
            },
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppNavigationBar(
  navigationItems: List<Screens>,
  currentRoute: String?,
  onItemClick: (Screens, Boolean) -> Unit,
  modifier: Modifier = Modifier,
  pureBlack: Boolean = false,
  slimNav: Boolean = false,
  glassEnabled: Boolean = false,
  onSearchLongClick: (() -> Unit)? = null,
) {
  val haptics = LocalHapticFeedback.current

  val tabRowContent: @Composable () -> Unit = {
    Row(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(56.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      navigationItems.forEach { screen ->
        val isSelected =
          remember(currentRoute, screen.route, navigationItems) {
            isRouteSelected(currentRoute, screen.route, navigationItems)
          }
        val iconRes =
          remember(isSelected, screen) {
            if (isSelected) screen.iconIdActive else screen.iconIdInactive
          }
        val itemColor by
          animateColorAsState(
            targetValue =
              when {
                isSelected -> MaterialTheme.colorScheme.primary
                pureBlack -> Color(0xFF8E8E93)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
              },
            label = "navItemColor",
          )

        val isSearchItem = screen == Screens.Search && onSearchLongClick != null
        val interactionSource = remember { MutableInteractionSource() }

        Column(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onItemClick(screen, isSelected) },
                onLongClick =
                  if (isSearchItem) {
                    {
                      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                      onSearchLongClick.invoke()
                    }
                  } else null,
              ),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            painter = painterResource(id = iconRes),
            contentDescription = stringResource(screen.titleId),
            modifier = Modifier.size(22.dp),
            tint = itemColor,
          )
          if (!slimNav) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = stringResource(screen.titleId),
              fontSize = 10.sp,
              lineHeight = 12.sp,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              color = itemColor,
            )
          }
        }
      }
    }
  }

  AppleTranslucentBarContainer(
    topHairline = true,
    pureBlack = pureBlack,
    modifier = modifier,
  ) {
    tabRowContent()
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiquidGlassBottomPill(
  navigationItems: List<Screens>,
  currentRoute: String?,
  onItemClick: (Screens, Boolean) -> Unit,
  modifier: Modifier = Modifier,
  pureBlack: Boolean = false,
  onSearchLongClick: (() -> Unit)? = null,
) {
  if (navigationItems.isEmpty()) return
  val haptics = LocalHapticFeedback.current
  val isDark = pureBlack || MaterialTheme.colorScheme.surface.luminance() < 0.5f
  val density = LocalDensity.current

  val selectedIndex =
    remember(currentRoute, navigationItems) {
      navigationItems
        .indexOfFirst { isRouteSelected(currentRoute, it.route, navigationItems) }
        .coerceAtLeast(0)
    }
  val animatedIndex by
    animateFloatAsState(
      targetValue = selectedIndex.toFloat(),
      animationSpec = spring(dampingRatio = 0.8f, stiffness = 380f),
      label = "navPillIndicator",
    )

  val activeColor = MaterialTheme.colorScheme.primary
  val capsuleBg = activeColor.copy(alpha = if (isDark) 0.18f else 0.12f)
  val capsuleBorder = activeColor.copy(alpha = if (isDark) 0.30f else 0.22f)
  val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

  Box(
    modifier =
      modifier
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 12.dp)
        .fillMaxWidth()
        .height(62.dp)
        .liquidGlass(
          shape = CircleShape,
          isDark = isDark,
          shadowElevation = 12.dp,
        ),
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(4.dp),
    ) {
      val tabWidth = maxWidth / navigationItems.size
      val tabWidthPx = with(density) { tabWidth.toPx() }

      Box(
        modifier =
          Modifier
            .offset { IntOffset((animatedIndex * tabWidthPx).roundToInt(), 0) }
            .width(tabWidth)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(capsuleBg)
            .border(width = 0.5.dp, color = capsuleBorder, shape = CircleShape),
      )

      Row(modifier = Modifier.fillMaxSize()) {
        navigationItems.forEach { screen ->
          val isSelected =
            remember(currentRoute, screen.route, navigationItems) {
              isRouteSelected(currentRoute, screen.route, navigationItems)
            }
          val iconRes =
            remember(isSelected, screen) {
              if (isSelected) screen.iconIdActive else screen.iconIdInactive
            }
          val itemColor by
            animateColorAsState(
              targetValue = if (isSelected) activeColor else inactiveColor,
              label = "liquidNavItemColor",
            )
          val interactionSource = remember { MutableInteractionSource() }
          val isPressed by interactionSource.collectIsPressedAsState()
          val pressScale by
            animateFloatAsState(
              targetValue = if (isPressed) 0.90f else 1f,
              animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
              label = "liquidNavPressScale",
            )
          val iconScale by
            animateFloatAsState(
              targetValue = if (isSelected) 1.08f else 1.0f,
              animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
              label = "liquidNavIconScale",
            )
          val isSearchItem = screen == Screens.Search && onSearchLongClick != null

          Column(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(CircleShape)
                .graphicsLayer {
                  scaleX = pressScale
                  scaleY = pressScale
                }
                .combinedClickable(
                  interactionSource = interactionSource,
                  indication = null,
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onItemClick(screen, isSelected)
                  },
                  onLongClick =
                    if (isSearchItem) {
                      {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSearchLongClick.invoke()
                      }
                    } else null,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              painter = painterResource(id = iconRes),
              contentDescription = stringResource(screen.titleId),
              modifier =
                Modifier.size(22.dp).graphicsLayer {
                  scaleX = iconScale
                  scaleY = iconScale
                },
              tint = itemColor,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = stringResource(screen.titleId),
              fontSize = 10.sp,
              lineHeight = 12.sp,
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              color = itemColor,
            )
          }
        }
      }
    }
  }
}
