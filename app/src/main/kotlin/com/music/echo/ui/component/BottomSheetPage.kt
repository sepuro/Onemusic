package echo.music.iad1tya.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.nothing

val LocalBottomSheetPageState = compositionLocalOf { BottomSheetPageState() }

@Stable
class BottomSheetPageState(
  isVisible: Boolean = false,
  content: @Composable ColumnScope.() -> Unit = {},
) {
  var isVisible by mutableStateOf(isVisible)
  var content by mutableStateOf(content)

  fun show(content: @Composable ColumnScope.() -> Unit) {
    isVisible = true
    this.content = content
  }

  fun dismiss() {
    isVisible = false
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetPage(
  modifier: Modifier = Modifier,
  state: BottomSheetPageState,
  background: Color =
    liquidGlassSheetContainerColor(MaterialTheme.colorScheme.surface.luminance() < 0.5f),
) {
  val focusManager = LocalFocusManager.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing

  AnimatedBottomSheet(
    isVisible = state.isVisible,
    onDismissRequest = {
      focusManager.clearFocus()
      state.isVisible = false
    },
    sheetState = sheetState,
    shape =
      if (isNothing) RoundedCornerShape(topStart = tokens.sheetRadius, topEnd = tokens.sheetRadius)
      else liquidGlassSheetShape,
    containerColor = if (isNothing) tokens.surface1 else background,
    contentColor = if (isNothing) tokens.textPrimary else MaterialTheme.colorScheme.onSurface,
    scrimColor = if (isNothing) BottomSheetDefaults.ScrimColor else Color.Black.copy(alpha = 0.42f),
    dragHandle = {
      if (isNothing) {
        Box(
          modifier =
            Modifier.padding(vertical = 12.dp)
              .size(width = 32.dp, height = 4.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(tokens.textMuted),
        )
      } else {
        LiquidGlassDragHandle()
      }
    },
    modifier = modifier.fillMaxHeight(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
      state.content(this)
    }
  }
}
