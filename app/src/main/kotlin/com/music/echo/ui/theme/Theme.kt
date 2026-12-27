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

val OnemusicBlueDark = Color(0xFF3B82F6)
val OnemusicBlueLight = Color(0xFF0A66FF)
val OnemusicBlueGlow = Color(0xFF60A5FA)
val OnemusicObsidianBg = Color(0xFF0A0C10)
val OnemusicObsidianLow = Color(0xFF10141C)
val OnemusicObsidianSurface = Color(0xFF151B24)
val OnemusicObsidianHigh = Color(0xFF1D2531)
val OnemusicPorcelainBg = Color(0xFFF8FAFF)
val OnemusicPorcelainSurface = Color(0xFFEDF2FB)
val OnemusicPorcelainHigh = Color(0xFFE3EBF8)
val OnemusicSecondaryText = Color(0xFF8E9BB0)

val AppleAccent = OnemusicBlueDark
val AppleSecondaryText = OnemusicSecondaryText
val AppleDarkElevated = OnemusicObsidianSurface
val AppleLightGrouped = OnemusicPorcelainSurface

val DefaultThemeColor = OnemusicBlueDark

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
        isDefaultBrand && darkTheme && pureBlack -> baseColorScheme.pureBlack(true)
        isDefaultBrand -> baseColorScheme
        !isNothingTheme && darkTheme && pureBlack -> baseColorScheme.pureBlack(true)
        !isNothingTheme && darkTheme && !isMonochrome ->
          baseColorScheme.copy(
            surfaceTint = Color.Transparent,
            background = OnemusicObsidianBg,
            surface = OnemusicObsidianBg,
            surfaceVariant = OnemusicObsidianSurface,
            onSurfaceVariant = Color(0xFF94A3B8),
            surfaceContainerLowest = Color(0xFF07090D),
            surfaceContainerLow = OnemusicObsidianLow,
            surfaceContainer = OnemusicObsidianSurface,
            surfaceContainerHigh = OnemusicObsidianHigh,
            surfaceContainerHighest = Color(0xFF263040),
            outlineVariant = Color(0xFF1E293B),
          )
        !isNothingTheme && !darkTheme && !isMonochrome ->
          baseColorScheme.copy(
            surfaceTint = Color.Transparent,
            background = OnemusicPorcelainBg,
            surface = OnemusicPorcelainBg,
            surfaceVariant = OnemusicPorcelainSurface,
            onSurfaceVariant = Color(0xFF64748B),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF2F6FE),
            surfaceContainer = OnemusicPorcelainSurface,
            surfaceContainerHigh = OnemusicPorcelainHigh,
            surfaceContainerHighest = Color(0xFFD6E2F5),
            outlineVariant = Color(0xFFCBD5E1),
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
      primary = Color(0xFF3B82F6),
      onPrimary = Color.White,
      primaryContainer = Color(0xFF162647),
      onPrimaryContainer = Color(0xFFBFDBFE),
      inversePrimary = Color(0xFF60A5FA),
      secondary = Color(0xFF60A5FA),
      onSecondary = Color.White,
      secondaryContainer = Color(0xFF172947),
      onSecondaryContainer = Color(0xFF93C5FD),
      tertiary = Color(0xFF818CF8),
      onTertiary = Color.White,
      tertiaryContainer = Color(0xFF1E224A),
      onTertiaryContainer = Color(0xFFC7D2FE),
      background = Color(0xFF0A0C10),
      onBackground = Color(0xFFF8FAFC),
      surface = Color(0xFF0A0C10),
      onSurface = Color(0xFFF8FAFC),
      surfaceVariant = Color(0xFF151B24),
      onSurfaceVariant = Color(0xFF94A3B8),
      surfaceTint = Color.Transparent,
      inverseSurface = Color(0xFFE2E8F0),
      inverseOnSurface = Color(0xFF0A0C10),
      surfaceBright = Color(0xFF1D2531),
      surfaceDim = Color(0xFF07090D),
      surfaceContainerLowest = Color(0xFF07090D),
      surfaceContainerLow = Color(0xFF10141C),
      surfaceContainer = Color(0xFF151B24),
      surfaceContainerHigh = Color(0xFF1D2531),
      surfaceContainerHighest = Color(0xFF263040),
      outline = Color(0xFF334155),
      outlineVariant = Color(0xFF1E293B),
      scrim = Color.Black,
    )
  } else {
    lightColorScheme(
      primary = Color(0xFF0A66FF),
      onPrimary = Color.White,
      primaryContainer = Color(0xFFD8E6FF),
      onPrimaryContainer = Color(0xFF0046B8),
      inversePrimary = Color(0xFF60A5FA),
      secondary = Color(0xFF2563EB),
      onSecondary = Color.White,
      secondaryContainer = Color(0xFFD8E6FF),
      onSecondaryContainer = Color(0xFF0046B8),
      tertiary = Color(0xFF4F46E5),
      onTertiary = Color.White,
      tertiaryContainer = Color(0xFFE0E7FF),
      onTertiaryContainer = Color(0xFF312E81),
      background = Color(0xFFF8FAFF),
      onBackground = Color(0xFF0B1220),
      surface = Color(0xFFF8FAFF),
      onSurface = Color(0xFF0B1220),
      surfaceVariant = Color(0xFFEDF2FB),
      onSurfaceVariant = Color(0xFF64748B),
      surfaceTint = Color.Transparent,
      inverseSurface = Color(0xFF151B24),
      inverseOnSurface = Color(0xFFF8FAFC),
      surfaceBright = Color.White,
      surfaceDim = Color(0xFFE3EBF8),
      surfaceContainerLowest = Color.White,
      surfaceContainerLow = Color(0xFFF2F6FE),
      surfaceContainer = Color(0xFFEDF2FB),
      surfaceContainerHigh = Color(0xFFE3EBF8),
      surfaceContainerHighest = Color(0xFFD6E2F5),
      outline = Color(0xFF94A3B8),
      outlineVariant = Color(0xFFCBD5E1),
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
