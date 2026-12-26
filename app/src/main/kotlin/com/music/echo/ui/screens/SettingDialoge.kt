package echo.music.iad1tya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.innertube.utils.parseCookieString
import echo.music.iad1tya.BuildConfig
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.AccountEmailKey
import echo.music.iad1tya.constants.InnerTubeCookieKey
import echo.music.iad1tya.constants.UseLoginForBrowse
import echo.music.iad1tya.constants.YtmSyncKey
import echo.music.iad1tya.ui.component.ApplyLiquidGlassWindowBlur
import echo.music.iad1tya.ui.component.EchoSwitch
import echo.music.iad1tya.ui.component.LiquidGlassDragHandle
import echo.music.iad1tya.ui.component.Material3SettingsGroup
import echo.music.iad1tya.ui.component.Material3SettingsItem
import echo.music.iad1tya.ui.component.liquidGlassSheetContainerColor
import echo.music.iad1tya.ui.component.liquidGlassSheetShape
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.nothing
import echo.music.iad1tya.utils.rememberPreference
import echo.music.iad1tya.viewmodels.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingDialoge(
  onDismissRequest: () -> Unit,
  onNavigate: (String) -> Unit,
  homeViewModel: HomeViewModel,
) {
  val (innerTubeCookie, _) = rememberPreference(InnerTubeCookieKey, "")
  val isLoggedIn =
    remember(innerTubeCookie) {
      innerTubeCookie.isNotEmpty() && "SAPISID" in parseCookieString(innerTubeCookie)
    }

  val (accountEmail, _) = rememberPreference(AccountEmailKey, "")
  val accountName by homeViewModel.accountName.collectAsState()
  val accountImageUrl by homeViewModel.accountImageUrl.collectAsState()

  val (useLoginForBrowse, onUseLoginForBrowseChange) = rememberPreference(UseLoginForBrowse, true)
  val (ytmSync, onYtmSyncChange) = rememberPreference(YtmSyncKey, true)

  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

  ModalBottomSheet(
    onDismissRequest = onDismissRequest,
    sheetState = sheetState,
    shape =
      if (isNothing) RoundedCornerShape(topStart = tokens.sheetRadius, topEnd = tokens.sheetRadius)
      else liquidGlassSheetShape,
    scrimColor = Color.Black.copy(alpha = 0.42f),
    dragHandle = {
      if (isNothing) {
        Box(
          modifier =
            Modifier.padding(vertical = 12.dp)
              .size(width = 40.dp, height = 4.dp)
              .clip(CircleShape)
              .background(tokens.textMuted),
        )
      } else {
        LiquidGlassDragHandle()
      }
    },
    containerColor = if (isNothing) tokens.surface1 else liquidGlassSheetContainerColor(isDark),
    tonalElevation = 0.dp,
  ) {
    if (!isNothing) {
      ApplyLiquidGlassWindowBlur()
    }
    val onSecondaryColor =
      if (isNothing) tokens.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(bottom = 32.dp, start = 16.dp, end = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Account Group
      Material3SettingsGroup(
        title = "Account",
        compact = true,
        items =
          buildList {
            add(
              Material3SettingsItem(
                title = { Text(if (isLoggedIn) accountName else "Anonymous") },
                description = {
                  Text(if (isLoggedIn) accountEmail.ifEmpty { "Logged In" } else "Not Logged In")
                },
                icon = painterResource(R.drawable.account),
                trailingContent =
                  if (isLoggedIn && !accountImageUrl.isNullOrBlank()) {
                    {
                      AsyncImage(
                        model = accountImageUrl,
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(40.dp).clip(CircleShape),
                      )
                    }
                  } else null,
                onClick = {
                  onDismissRequest()
                  if (isLoggedIn) onNavigate("settings/account") else onNavigate("login")
                },
              ),
            )
            add(
              Material3SettingsItem(
                title = { Text(stringResource(R.string.ai_lyrics_translation)) },
                description = { Text(stringResource(R.string.setting_desc_ai)) },
                customIcon = {
                  Text(
                    text = "Ai",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                  )
                },
                onClick = {
                  onDismissRequest()
                  onNavigate("settings/ai")
                },
              ),
            )
            add(
              Material3SettingsItem(
                title = { Text("Extensions") },
                description = { Text("Manage third-party content plugins") },
                icon = painterResource(R.drawable.extension),
                onClick = {
                  onDismissRequest()
                  onNavigate("settings/extensions")
                },
              ),
            )
            add(
              Material3SettingsItem(
                title = {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Onemusic Wrapped")
                    Spacer(Modifier.width(8.dp))
                    Surface(
                      color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                      shape = RoundedCornerShape(6.dp),
                    ) {
                      Text(
                        text = "2026",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style =
                          MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                          ),
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                },
                description = { Text("Your year in sound & personal music recap") },
                icon = painterResource(R.drawable.ic_echo_wrapped),
                onClick = {
                  onDismissRequest()
                  onNavigate("wrapped")
                },
              ),
            )
          },
      )

      if (isLoggedIn) {
        Material3SettingsGroup(
          title = "Preferences",
          compact = true,
          items =
            listOf(
              Material3SettingsItem(
                title = { Text("Use Account for Browsing") },
                icon = painterResource(R.drawable.add_circle),
                trailingContent = {
                  EchoSwitch(
                    checked = useLoginForBrowse,
                    onCheckedChange = {
                      com.music.innertube.YouTube.useLoginForBrowse = it
                      onUseLoginForBrowseChange(it)
                    },
                  )
                },
                onClick = {
                  val newVal = !useLoginForBrowse
                  com.music.innertube.YouTube.useLoginForBrowse = newVal
                  onUseLoginForBrowseChange(newVal)
                },
              ),
              Material3SettingsItem(
                title = { Text("YouTube Music Sync") },
                icon = painterResource(R.drawable.cached),
                trailingContent = {
                  EchoSwitch(
                    checked = ytmSync,
                    onCheckedChange = onYtmSyncChange,
                  )
                },
                onClick = { onYtmSyncChange(!ytmSync) },
              ),
            ),
        )
      }

      Material3SettingsGroup(
        title = "App",
        compact = true,
        items =
          listOf(
            Material3SettingsItem(
              title = { Text(stringResource(R.string.settings)) },
              description = { Text(stringResource(R.string.setting_desc_settings_main)) },
              icon = painterResource(R.drawable.settings),
              onClick = {
                onDismissRequest()
                onNavigate("settings")
              },
            ),
            Material3SettingsItem(
              title = { Text("About") },
              icon = painterResource(R.drawable.info),
              trailingContent = {
                Text(
                  BuildConfig.VERSION_NAME,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              },
              onClick = {
                onDismissRequest()
                onNavigate("settings/about")
              },
            ),
          ),
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Text(
          text = "Onemusic",
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
          color = onSecondaryColor,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}
