@file:OptIn(
  ExperimentalMaterial3ExpressiveApi::class,
  ExperimentalLayoutApi::class,
  ExperimentalMaterial3Api::class,
)

package echo.music.iad1tya.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.DarkModeKey
import echo.music.iad1tya.constants.IsMonochromeThemeKey
import echo.music.iad1tya.constants.IsNothingThemeKey
import echo.music.iad1tya.constants.PureBlackKey
import echo.music.iad1tya.constants.PureBlackMiniPlayerKey
import echo.music.iad1tya.constants.SelectedThemeColorKey
import echo.music.iad1tya.ui.component.NothingDottedDivider
import echo.music.iad1tya.ui.component.NothingSectionHeader
import echo.music.iad1tya.ui.theme.DefaultThemeColor
import echo.music.iad1tya.ui.theme.NothingDarkTokens
import echo.music.iad1tya.ui.theme.NothingFonts
import echo.music.iad1tya.ui.theme.NothingLightTokens
import echo.music.iad1tya.ui.theme.NothingRed
import echo.music.iad1tya.ui.theme.NothingTextStyles
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.nothing
import echo.music.iad1tya.utils.rememberEnumPreference
import echo.music.iad1tya.utils.rememberPreference

private data class AccentSwatch(
  val name: String,
  val color: Color,
)

private val CuratedAccentSwatches =
  listOf(
    AccentSwatch("Cobalt", DefaultThemeColor),
    AccentSwatch("Indigo", Color(0xFF6366F1)),
    AccentSwatch("Emerald", Color(0xFF10B981)),
    AccentSwatch("Amber", Color(0xFFF59E0B)),
    AccentSwatch("Coral", Color(0xFFF43F5E)),
    AccentSwatch("Violet", Color(0xFF8B5CF6)),
  )

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ThemeScreen(navController: NavController, highlightKey: String? = null) {
  val (darkMode, onDarkModeChange) = rememberEnumPreference(DarkModeKey, DarkMode.AUTO)
  val (pureBlack, onPureBlackChangeRaw) = rememberPreference(PureBlackKey, defaultValue = false)
  val (_, onPureBlackMiniPlayerChange) =
    rememberPreference(PureBlackMiniPlayerKey, defaultValue = false)
  val (isMonochrome, onMonochromeChange) =
    rememberPreference(IsMonochromeThemeKey, defaultValue = false)
  val (isNothingTheme, onNothingThemeChange) =
    rememberPreference(IsNothingThemeKey, defaultValue = false)

  val onPureBlackChange: (Boolean) -> Unit = { enabled ->
    onPureBlackChangeRaw(enabled)
    onPureBlackMiniPlayerChange(enabled)
  }
  val (selectedThemeColorInt, onSelectedThemeColorChange) =
    rememberPreference(SelectedThemeColorKey, DefaultThemeColor.toArgb())

  val selectedThemeColor = Color(selectedThemeColorInt)

  val handleColorSelection: (Color) -> Unit = { color ->
    onNothingThemeChange(false)
    onMonochromeChange(false)
    onSelectedThemeColorChange(color.toArgb())
  }

  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing

  Scaffold(
    containerColor = if (isNothing) tokens.canvas else MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text =
              if (isNothing) stringResource(R.string.theme_colors).uppercase()
              else stringResource(R.string.theme_colors),
            style =
              if (isNothing) NothingTextStyles.screenTitle
              else MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          )
        },
        navigationIcon = {
          IconButton(onClick = { navController.navigateUp() }) {
            Icon(
              painterResource(R.drawable.arrow_back),
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = if (isNothing) tokens.canvas else MaterialTheme.colorScheme.background,
            scrolledContainerColor =
              if (isNothing) tokens.canvas else MaterialTheme.colorScheme.background,
          ),
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier =
        Modifier.fillMaxSize()
          .background(if (isNothing) tokens.canvas else MaterialTheme.colorScheme.background)
          .padding(innerPadding),
      contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 120.dp),
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      item {
        if (isNothing) {
          NothingSectionHeader(
            title = stringResource(R.string.theme_mode),
            showLiveDot = true,
            modifier = Modifier.padding(bottom = 14.dp),
          )
        } else {
          Text(
            text = stringResource(R.string.theme_mode),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp, start = 4.dp),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            NothingThemeModeCard(
              modifier = Modifier.weight(1f),
              title = stringResource(R.string.theme_mode_nothing),
              darkPreview = true,
              isSelected = isNothingTheme && darkMode != DarkMode.OFF,
              onClick = {
                onNothingThemeChange(true)
                onDarkModeChange(DarkMode.ON)
                onPureBlackChange(true)
                onMonochromeChange(false)
              },
            )
            NothingThemeModeCard(
              modifier = Modifier.weight(1f),
              title = stringResource(R.string.theme_mode_nothing_light),
              darkPreview = false,
              isSelected = isNothingTheme && darkMode == DarkMode.OFF,
              onClick = {
                onNothingThemeChange(true)
                onDarkModeChange(DarkMode.OFF)
                onPureBlackChange(false)
                onMonochromeChange(false)
              },
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            ThemeModeCard(
              modifier = Modifier.weight(1f),
              title = stringResource(R.string.dark_theme_follow_system),
              icon = Icons.Rounded.BrightnessAuto,
              isSelected = !isNothingTheme && darkMode == DarkMode.AUTO && !isMonochrome,
              onClick = {
                onNothingThemeChange(false)
                onDarkModeChange(DarkMode.AUTO)
                onPureBlackChange(false)
                onMonochromeChange(false)
              },
            )
            ThemeModeCard(
              modifier = Modifier.weight(1f),
              title = "Light",
              icon = Icons.Rounded.LightMode,
              isSelected = !isNothingTheme && darkMode == DarkMode.OFF && !isMonochrome,
              onClick = {
                onNothingThemeChange(false)
                onDarkModeChange(DarkMode.OFF)
                onPureBlackChange(false)
                onMonochromeChange(false)
              },
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            ThemeModeCard(
              modifier = Modifier.weight(1f),
              title = "Dark",
              icon = Icons.Rounded.DarkMode,
              isSelected =
                !isNothingTheme && darkMode == DarkMode.ON && !pureBlack && !isMonochrome,
              onClick = {
                onNothingThemeChange(false)
                onDarkModeChange(DarkMode.ON)
                onPureBlackChange(false)
                onMonochromeChange(false)
              },
            )
            ThemeModeCard(
              modifier = Modifier.weight(1f),
              title = "AMOLED",
              icon = Icons.Rounded.Contrast,
              isSelected = !isNothingTheme && pureBlack && !isMonochrome,
              onClick = {
                onNothingThemeChange(false)
                onDarkModeChange(DarkMode.ON)
                onPureBlackChange(true)
                onMonochromeChange(false)
              },
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            ThemeModeCard(
              modifier = Modifier.weight(1f),
              title = stringResource(R.string.theme_mode_monochrome),
              painter = painterResource(R.drawable.ic_monochrome_mode),
              isSelected = !isNothingTheme && isMonochrome && !pureBlack,
              onClick = {
                onNothingThemeChange(false)
                onMonochromeChange(true)
                onPureBlackChange(false)
              },
            )
            ThemeModeCard(
              modifier = Modifier.weight(1f),
              title = "Monochrome OLED",
              painter = painterResource(R.drawable.ic_monochrome_mode),
              isSelected = !isNothingTheme && isMonochrome && pureBlack,
              onClick = {
                onNothingThemeChange(false)
                onDarkModeChange(DarkMode.ON)
                onMonochromeChange(true)
                onPureBlackChange(true)
              },
            )
          }
        }
      }

      item {
        if (isNothing) {
          NothingDottedDivider(color = tokens.border, modifier = Modifier.padding(vertical = 8.dp))
        } else {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
          )
        }
      }

      item {
        if (isNothing) {
          NothingSectionHeader(
            title = "Accent Palette",
            subtitle = "LOCKED IN NOTHING",
            modifier = Modifier.padding(bottom = 14.dp),
          )
        } else {
          Text(
            text = "Accent Palette",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp, start = 4.dp),
          )
        }

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(if (isNothing) tokens.cardRadius else 22.dp),
          colors =
            CardDefaults.cardColors(
              containerColor =
                if (isNothing) tokens.surface1
                else MaterialTheme.colorScheme.surfaceContainerLow,
            ),
          elevation = CardDefaults.cardElevation(0.dp),
          border =
            BorderStroke(
              if (isNothing) 1.dp else 0.5.dp,
              if (isNothing) tokens.border
              else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            ),
        ) {
          val isPresetSelected =
            CuratedAccentSwatches.any { it.color.toArgb() == selectedThemeColorInt }
          val isCustomColor = !isNothingTheme && !isMonochrome && !isPresetSelected
          var showCustomPicker by rememberSaveable { mutableStateOf(isCustomColor) }

          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            if (isNothing) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NothingRed))
                Text(
                  text = stringResource(R.string.theme_mode_nothing_desc),
                  style = NothingTextStyles.body,
                  color = tokens.textSecondary,
                )
              }
            }

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              CuratedAccentSwatches.forEach { swatch ->
                val isSelected =
                  !isNothingTheme && !isMonochrome && selectedThemeColorInt == swatch.color.toArgb()
                AccentSwatchButton(
                  swatch = swatch,
                  isSelected = isSelected,
                  onClick = {
                    showCustomPicker = false
                    handleColorSelection(swatch.color)
                  },
                )
              }
            }

            HorizontalDivider(
              color =
                if (isNothing) tokens.border
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
              thickness = 0.5.dp,
            )

            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { showCustomPicker = !showCustomPicker }
                  .padding(horizontal = 8.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(34.dp)
                      .clip(CircleShape)
                      .background(
                        if (isCustomColor) selectedThemeColor
                        else if (isNothing) tokens.surface2
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                      )
                      .border(
                        0.5.dp,
                        if (isNothing) tokens.border
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        CircleShape,
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint =
                      if (isCustomColor) {
                        if (selectedThemeColor.luminance() > 0.5f) Color.Black else Color.White
                      } else if (isNothing) {
                        tokens.textPrimary
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                    modifier = Modifier.size(18.dp),
                  )
                }
                Column {
                  Text(
                    text = "Custom color",
                    style =
                      if (isNothing) NothingTextStyles.monoTimer.copy(fontWeight = FontWeight.Bold)
                      else MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isNothing) tokens.textPrimary else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text =
                      if (isCustomColor) {
                        "#%06X".format(0xFFFFFF and selectedThemeColorInt)
                      } else {
                        "Pick any accent hue"
                      },
                    style = MaterialTheme.typography.bodySmall,
                    color =
                      if (isNothing) tokens.textSecondary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Icon(
                imageVector =
                  if (showCustomPicker) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (showCustomPicker) "Collapse custom color" else "Expand custom color",
                tint = if (isNothing) tokens.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            AnimatedVisibility(visible = showCustomPicker && !isNothingTheme) {
              HsvColorPicker(
                initialColor = selectedThemeColor,
                onColorCommit = { handleColorSelection(it) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NothingThemeModeCard(
  modifier: Modifier = Modifier,
  title: String,
  darkPreview: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val previewTokens = if (darkPreview) NothingDarkTokens else NothingLightTokens
  val scale by
    animateFloatAsState(
      targetValue = if (isSelected) 1.02f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "nothingCardScale",
    )

  Box(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(RoundedCornerShape(22.dp))
        .background(previewTokens.surface1)
        .border(
          width = if (isSelected) 2.dp else 1.dp,
          color = if (isSelected) NothingRed else previewTokens.border,
          shape = RoundedCornerShape(22.dp),
        )
        .clickable(onClick = onClick)
        .padding(vertical = 22.dp, horizontal = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hardware dot-matrix badge preview
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier =
          Modifier.clip(CircleShape)
            .background(previewTokens.canvas)
            .border(1.dp, previewTokens.border, CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
      ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(NothingRed))
        Text(
          text = "OS",
          fontFamily = NothingFonts.DotMatrix,
          fontSize = 13.sp,
          letterSpacing = 1.4.sp,
          color = previewTokens.textPrimary,
        )
      }
      Text(
        text = title.uppercase(),
        fontFamily = NothingFonts.DotMatrix,
        fontSize = 14.sp,
        letterSpacing = 1.2.sp,
        color = previewTokens.textPrimary,
      )
    }
  }
}

@Composable
fun ThemeModeCard(
  modifier: Modifier = Modifier,
  title: String,
  icon: ImageVector? = null,
  painter: androidx.compose.ui.graphics.painter.Painter? = null,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  val scale by
    animateFloatAsState(
      targetValue = if (isSelected) 1.02f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "scale",
    )
  val borderWidth by
    animateDpAsState(
      targetValue =
        when {
          isSelected -> 2.dp
          isNothing -> 1.dp
          else -> 0.5.dp
        },
      animationSpec = spring(stiffness = Spring.StiffnessMedium),
      label = "borderWidth",
    )

  val borderColor =
    when {
      isNothing && isSelected -> NothingRed
      isNothing -> tokens.border
      isSelected -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    }

  val backgroundBrush =
    when {
      isNothing ->
        Brush.linearGradient(
          colors =
            listOf(
              if (isSelected) tokens.surface2 else tokens.surface1,
              if (isSelected) tokens.surface2 else tokens.surface1,
            ),
        )
      isSelected ->
        Brush.linearGradient(
          colors =
            listOf(
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
              MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            ),
        )
      else ->
        Brush.linearGradient(
          colors =
            listOf(
              MaterialTheme.colorScheme.surfaceContainerLow,
              MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        )
    }

  Box(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(RoundedCornerShape(if (isNothing) tokens.cardRadius else 22.dp))
        .background(backgroundBrush)
        .border(
          borderWidth,
          borderColor,
          RoundedCornerShape(if (isNothing) tokens.cardRadius else 22.dp),
        )
        .clickable(onClick = onClick)
        .padding(vertical = 24.dp, horizontal = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      if (painter != null) {
        Icon(
          painter = painter,
          contentDescription = null,
          tint =
            when {
              isNothing && isSelected -> tokens.textPrimary
              isNothing -> tokens.textSecondary
              isSelected -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
          modifier = Modifier.size(32.dp),
        )
      } else if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint =
            when {
              isNothing && isSelected -> tokens.textPrimary
              isNothing -> tokens.textSecondary
              isSelected -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
          modifier = Modifier.size(32.dp),
        )
      }
      Text(
        text = if (isNothing) title.uppercase() else title,
        style =
          if (isNothing) NothingTextStyles.monoTimer.copy(fontWeight = FontWeight.Bold)
          else MaterialTheme.typography.titleMedium,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        color =
          when {
            isNothing && isSelected -> tokens.textPrimary
            isNothing -> tokens.textSecondary
            isSelected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurface
          },
      )
    }
  }
}

@Composable
private fun AccentSwatchButton(
  swatch: AccentSwatch,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue =
        when {
          isPressed -> 0.9f
          isSelected -> 1.08f
          else -> 1f
        },
      animationSpec =
        spring(
          dampingRatio = 0.72f,
          stiffness = Spring.StiffnessMediumLow,
        ),
      label = "accentSwatchScale",
    )
  val checkTint = if (swatch.color.luminance() > 0.5f) Color.Black else Color.White

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier =
      Modifier.widthIn(min = 52.dp)
        .clip(RoundedCornerShape(14.dp))
        .semantics { selected = isSelected }
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          role = Role.RadioButton,
          onClick = onClick,
        )
        .padding(vertical = 2.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(44.dp)
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
          }
          .clip(CircleShape)
          .background(swatch.color)
          .border(
            width = if (isSelected) 2.dp else 0.5.dp,
            color =
              if (isSelected) {
                if (isNothing) tokens.textPrimary else MaterialTheme.colorScheme.onSurface
              } else {
                Color.White.copy(alpha = 0.16f)
              },
            shape = CircleShape,
          ),
    ) {
      if (isSelected) {
        Icon(
          imageVector = Icons.Rounded.Check,
          contentDescription = "${swatch.name} selected",
          tint = checkTint,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    Text(
      text = if (isNothing) swatch.name.uppercase() else swatch.name,
      style =
        if (isNothing) {
          NothingTextStyles.monoBadge.copy(fontSize = 10.sp)
        } else {
          MaterialTheme.typography.labelSmall.copy(
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
          )
        },
      color =
        when {
          isNothing && isSelected -> tokens.textPrimary
          isNothing -> tokens.textSecondary
          isSelected -> MaterialTheme.colorScheme.onSurface
          else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
      textAlign = TextAlign.Center,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun HsvColorPicker(
  modifier: Modifier = Modifier,
  initialColor: Color,
  onColorCommit: (Color) -> Unit,
) {
  var hsv by remember {
    val h = FloatArray(3)
    android.graphics.Color.colorToHSV(initialColor.toArgb(), h)
    mutableStateOf(h)
  }

  LaunchedEffect(initialColor) {
    val currentC = android.graphics.Color.HSVToColor(hsv)
    if (currentC != initialColor.toArgb()) {
      val h = FloatArray(3)
      android.graphics.Color.colorToHSV(initialColor.toArgb(), h)
      hsv = h
    }
  }

  var hue by remember { mutableFloatStateOf(hsv[0]) }
  var saturation by remember { mutableFloatStateOf(hsv[1]) }
  var value by remember { mutableFloatStateOf(hsv[2]) }

  LaunchedEffect(hsv) {
    hue = hsv[0]
    saturation = hsv[1]
    value = hsv[2]
  }

  fun getLocalColor(): Color =
    Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value)))

  fun commitColor() {
    hsv = floatArrayOf(hue, saturation, value)
    onColorCommit(getLocalColor())
  }

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(60.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(getLocalColor()),
    )

    CustomColorSlider(
      value = hue,
      onValueChange = { hue = it },
      onValueChangeFinished = { commitColor() },
      valueRange = 0f..360f,
      label = "Hue",
      brush =
        Brush.horizontalGradient(
          colors =
            listOf(
              Color.Red,
              Color.Yellow,
              Color.Green,
              Color.Cyan,
              Color.Blue,
              Color.Magenta,
              Color.Red,
            ),
        ),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomColorSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  onValueChangeFinished: () -> Unit,
  valueRange: ClosedFloatingPointRange<Float>,
  label: String,
  brush: Brush,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(bottom = 8.dp),
    )
    Box(
      modifier =
        Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(16.dp)).background(brush),
      contentAlignment = Alignment.CenterStart,
    ) {
      Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        colors =
          SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Color.Transparent,
            inactiveTrackColor = Color.Transparent,
          ),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
