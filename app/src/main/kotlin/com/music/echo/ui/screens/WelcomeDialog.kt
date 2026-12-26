package echo.music.iad1tya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import echo.music.iad1tya.BuildConfig
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.component.ApplyLiquidGlassWindowBlur
import echo.music.iad1tya.ui.component.liquidGlassDialogShape
import echo.music.iad1tya.ui.component.liquidGlassSheetContainerColor
import echo.music.iad1tya.ui.component.liquidGlassSpecularBorder

@Composable
fun WelcomeDialog(onDismissRequest: () -> Unit) {
  val uriHandler = LocalUriHandler.current
  val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
  val primary = MaterialTheme.colorScheme.primary
  val onSurface = MaterialTheme.colorScheme.onSurface
  val brandWordmark =
    remember(primary, onSurface) {
      buildAnnotatedString {
        withStyle(SpanStyle(color = onSurface, fontWeight = FontWeight.ExtraBold)) {
          append("One")
        }
        withStyle(SpanStyle(color = primary, fontWeight = FontWeight.Normal)) {
          append("music")
        }
      }
    }

  Dialog(
    onDismissRequest = onDismissRequest,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    ApplyLiquidGlassWindowBlur()
    Surface(
      modifier =
        Modifier.padding(24.dp)
          .fillMaxWidth()
          .border(0.75.dp, liquidGlassSpecularBorder(isDark), liquidGlassDialogShape),
      shape = liquidGlassDialogShape,
      color = liquidGlassSheetContainerColor(isDark),
      tonalElevation = 0.dp,
      shadowElevation = 0.dp,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 28.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier.size(84.dp)
              .background(
                color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.04f),
                shape = CircleShape,
              )
              .border(0.75.dp, liquidGlassSpecularBorder(isDark), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_onemusic_mark),
            contentDescription = "Onemusic",
            tint = primary,
            modifier = Modifier.size(44.dp),
          )
        }

        Text(
          text = brandWordmark,
          fontSize = 30.sp,
          letterSpacing = (-0.8).sp,
          maxLines = 1,
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = primary.copy(alpha = 0.12f),
          ) {
            Text(
              text = BuildConfig.VERSION_NAME,
              style = MaterialTheme.typography.labelSmall,
              color = primary,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        Text(
          text = "A minimal, open-source music player designed for clarity and smooth playback.",
          style = MaterialTheme.typography.bodyMedium,
          color = onSurface.copy(alpha = 0.72f),
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
          onClick = { uriHandler.openUri("https://github.com/sepuro/Onemusic") },
          modifier = Modifier.fillMaxWidth().height(50.dp),
          shape = CircleShape,
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.07f),
              contentColor = onSurface,
            ),
        ) {
          Icon(
            painter = painterResource(id = R.drawable.github),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("View on GitHub", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        Button(
          onClick = onDismissRequest,
          modifier = Modifier.fillMaxWidth().height(50.dp),
          shape = CircleShape,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = primary,
              contentColor = Color.White,
            ),
        ) {
          Text("Continue", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
      }
    }
  }
}
