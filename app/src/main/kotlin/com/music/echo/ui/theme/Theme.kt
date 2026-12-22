package echo.music.iad1tya.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score
import echo.music.iad1tya.constants.AppFont
import echo.music.iad1tya.constants.SelectedFontKey
import echo.music.iad1tya.utils.rememberPreference

val AppleAccent = Color(0xFFFA243C)
val AppleSecondaryText = Color(0xFF8E8E93)
val AppleDarkElevated = Color(0xFF1C1C1E)
val AppleLightGrouped = Color(0xFFF2F2F7)

val DefaultThemeColor = AppleAccent

@Composable
fun echomusicTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  pureBlack: Boolean = false,
  isMonochrome: Boolean = false,
  isNothingTheme: Boolean = false,
  themeColor: Color = DefaultThemeColor,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val selectedFontValue by rememberPreference(SelectedFontKey, AppFont.SYSTEM.value)
  val customFontPathValue by rememberPreference(echo.music.iad1tya.constants.CustomFontPathKey, "")

  val brandFont =
    remember(selectedFontValue, customFontPathValue) {
      when (AppFont.fromValue(selectedFontValue)) {
        AppFont.SYSTEM -> FontFamily.Default
        AppFont.GOOGLE_SANS -> GoogleSansFontFamily
        AppFont.SANS_FLEX -> SansFlexFontFamily
        AppFont.OUTFIT -> OutfitFontFamily
        AppFont.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
        AppFont.CUSTOM -> {
          try {
            if (customFontPathValue.isNotEmpty() && java.io.File(customFontPathValue).exists()) {
              val typeface = android.graphics.Typeface.createFromFile(customFontPathValue)
              FontFamily(androidx.compose.ui.text.font.Typeface(typeface))
            } else {
              FontFamily.Default
            }
          } catch (e: Exception) {
            FontFamily.Default
          }
        }
      }
    }

  val useSystemDynamicColor = false

  val isDefaultBrand = !isNothingTheme && !isMonochrome && themeColor == DefaultThemeColor

  val baseColorScheme =
    if (isNothingTheme) {
      remember(darkTheme) { nothingColorScheme(darkTheme) }
    } else if (isMonochrome) {
      val dynamicMono =
        rememberDynamicColorScheme(
          seedColor = Color(0xFF808080),
          isDark = darkTheme,
          specVersion = ColorSpec.SpecVersion.SPEC_2025,
          style = PaletteStyle.Monochrome,
        )
      remember(dynamicMono) { dynamicMono.toGrayscaleColorScheme() }
    } else if (isDefaultBrand) {
      remember(darkTheme) { appleMusicColorScheme(darkTheme) }
    } else if (useSystemDynamicColor) {
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
      rememberDynamicColorScheme(
        seedColor = themeColor,
        isDark = darkTheme,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        style = PaletteStyle.TonalSpot,
      )
    }

  val colorScheme =
    remember(baseColorScheme, pureBlack, darkTheme, isMonochrome, isNothingTheme, isDefaultBrand) {
      when {
        isDefaultBrand -> baseColorScheme
        !isNothingTheme && darkTheme && pureBlack -> baseColorScheme.pureBlack(true)
        !isNothingTheme && !darkTheme && !isMonochrome ->
          baseColorScheme.copy(
            surfaceTint = Color.Transparent,
            background = Color.White,
            surface = Color.White,
            surfaceVariant = Color(0xFFF2F2F7),
            onSurfaceVariant = Color(0xFF8E8E93),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF9F9FB),
            surfaceContainer = Color(0xFFF2F2F7),
            surfaceContainerHigh = Color(0xFFE5E5EA),
            outlineVariant = Color(0xFFC6C6C8),
          )
        else -> baseColorScheme
      }
    }

  val nothingTokens =
    remember(darkTheme) {
      if (darkTheme) NothingDarkTokens else NothingLightTokens
    }

  val activeTypography =
    remember(isNothingTheme, brandFont) {
      if (isNothingTheme) nothingTypography() else getTypography(brandFont)
    }

  val activeShapes =
    if (isNothingTheme) {
      remember { nothingShapes() }
    } else {
      MaterialTheme.shapes.copy(
        extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
      )
    }

  CompositionLocalProvider(
    LocalIsNothingTheme provides isNothingTheme,
    LocalNothingTokens provides nothingTokens,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = activeTypography,
      shapes = activeShapes,
      content = content,
    )
  }
}

private fun appleMusicColorScheme(darkTheme: Boolean): ColorScheme =
  if (darkTheme) {
    darkColorScheme(
      primary = AppleAccent,
      onPrimary = Color.White,
      primaryContainer = Color(0xFF3A1219),
      onPrimaryContainer = Color(0xFFFFB3BC),
      inversePrimary = AppleAccent,
      secondary = AppleAccent,
      onSecondary = Color.White,
      secondaryContainer = Color(0xFF2C2C2E),
      onSecondaryContainer = AppleAccent,
      tertiary = AppleAccent,
      onTertiary = Color.White,
      tertiaryContainer = Color(0xFF3A1219),
      onTertiaryContainer = Color(0xFFFFB3BC),
      background = Color.Black,
      onBackground = Color.White,
      surface = Color.Black,
      onSurface = Color.White,
      surfaceVariant = AppleDarkElevated,
      onSurfaceVariant = AppleSecondaryText,
      surfaceTint = Color.Transparent,
      inverseSurface = Color(0xFFE5E5EA),
      inverseOnSurface = Color.Black,
      surfaceBright = Color(0xFF2C2C2E),
      surfaceDim = Color.Black,
      surfaceContainerLowest = Color.Black,
      surfaceContainerLow = Color(0xFF121214),
      surfaceContainer = AppleDarkElevated,
      surfaceContainerHigh = Color(0xFF2C2C2E),
      surfaceContainerHighest = Color(0xFF3A3A3C),
      outline = Color(0xFF48484A),
      outlineVariant = Color(0xFF38383A),
      scrim = Color.Black,
    )
  } else {
    lightColorScheme(
      primary = AppleAccent,
      onPrimary = Color.White,
      primaryContainer = Color(0xFFFFE5E8),
      onPrimaryContainer = AppleAccent,
      inversePrimary = Color(0xFFFFB3BC),
      secondary = AppleAccent,
      onSecondary = Color.White,
      secondaryContainer = AppleLightGrouped,
      onSecondaryContainer = AppleAccent,
      tertiary = AppleAccent,
      onTertiary = Color.White,
      tertiaryContainer = Color(0xFFFFE5E8),
      onTertiaryContainer = AppleAccent,
      background = Color.White,
      onBackground = Color.Black,
      surface = Color.White,
      onSurface = Color.Black,
      surfaceVariant = AppleLightGrouped,
      onSurfaceVariant = AppleSecondaryText,
      surfaceTint = Color.Transparent,
      inverseSurface = AppleDarkElevated,
      inverseOnSurface = Color.White,
      surfaceBright = Color.White,
      surfaceDim = AppleLightGrouped,
      surfaceContainerLowest = Color.White,
      surfaceContainerLow = Color(0xFFF9F9FB),
      surfaceContainer = AppleLightGrouped,
      surfaceContainerHigh = Color(0xFFE5E5EA),
      surfaceContainerHighest = Color(0xFFD1D1D6),
      outline = Color(0xFFC6C6C8),
      outlineVariant = Color(0xFFC6C6C8),
      scrim = Color.Black,
    )
  }

fun Bitmap.extractThemeColor(): Color {
  val colorsToPopulation =
    Palette.from(this).maximumColorCount(8).generate().swatches.associate {
      it.rgb to it.population
    }
  val rankedColors = Score.score(colorsToPopulation)
  return Color(rankedColors.first())
}

fun Bitmap.extractGradientColors(): List<Color> {
  val extractedColors =
    Palette.from(this).maximumColorCount(64).generate().swatches.associate {
      it.rgb to it.population
    }

  val orderedColors =
    Score.score(extractedColors, 2, 0xff4285f4.toInt(), true).sortedByDescending {
      Color(it).luminance()
    }

  return if (orderedColors.size >= 2) listOf(Color(orderedColors[0]), Color(orderedColors[1]))
  else listOf(Color(0xFF595959), Color(0xFF0D0D0D))
}

fun ColorScheme.pureBlack(apply: Boolean) =
  if (apply)
    copy(
      surface = Color.Black,
      background = Color.Black,
      surfaceContainerLowest = Color.Black,
      surfaceContainerLow = Color(0xFF0C0C0C),
      surfaceContainer = Color(0xFF141414),
      surfaceContainerHigh = Color(0xFF1B1B1B),
      surfaceContainerHighest = Color(0xFF222222),
    )
  else this

fun ColorScheme.toGrayscaleColorScheme(): ColorScheme {
  fun convert(color: Color): Color {
    val hsl = FloatArray(3)
    androidx.core.graphics.ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = 0f
    return Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl)).copy(alpha = color.alpha)
  }

  return copy(
    primary = convert(primary),
    onPrimary = convert(onPrimary),
    primaryContainer = convert(primaryContainer),
    onPrimaryContainer = convert(onPrimaryContainer),
    inversePrimary = convert(inversePrimary),
    secondary = convert(secondary),
    onSecondary = convert(onSecondary),
    secondaryContainer = convert(secondaryContainer),
    onSecondaryContainer = convert(onSecondaryContainer),
    tertiary = convert(tertiary),
    onTertiary = convert(onTertiary),
    tertiaryContainer = convert(tertiaryContainer),
    onTertiaryContainer = convert(onTertiaryContainer),
    background = convert(background),
    onBackground = convert(onBackground),
    surface = convert(surface),
    onSurface = convert(onSurface),
    surfaceVariant = convert(surfaceVariant),
    onSurfaceVariant = convert(onSurfaceVariant),
    surfaceTint = convert(surfaceTint),
    inverseSurface = convert(inverseSurface),
    inverseOnSurface = convert(inverseOnSurface),
    error = convert(error),
    onError = convert(onError),
    errorContainer = convert(errorContainer),
    onErrorContainer = convert(onErrorContainer),
    outline = convert(outline),
    outlineVariant = convert(outlineVariant),
    scrim = convert(scrim),
    surfaceBright = convert(surfaceBright),
    surfaceDim = convert(surfaceDim),
    surfaceContainer = convert(surfaceContainer),
    surfaceContainerHigh = convert(surfaceContainerHigh),
    surfaceContainerHighest = convert(surfaceContainerHighest),
    surfaceContainerLow = convert(surfaceContainerLow),
    surfaceContainerLowest = convert(surfaceContainerLowest),
  )
}

val ColorSaver =
  object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)

    override fun SaverScope.save(value: Color): Int = value.toArgb()
  }
