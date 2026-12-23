package echo.music.iad1tya.ui.screens.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavController
import echo.music.iad1tya.LocalPlayerAwareWindowInsets
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.BlockedArtistsKey
import echo.music.iad1tya.ui.component.AppleHairlineDivider
import echo.music.iad1tya.ui.component.EmptyPlaceholder
import echo.music.iad1tya.utils.dataStore
import echo.music.iad1tya.utils.rememberPreference
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedArtistsScreen(navController: NavController) {
  val context = LocalContext.current
  val blockedArtists by
    rememberPreference(key = BlockedArtistsKey, defaultValue = emptySet<String>())
  val coroutineScope = rememberCoroutineScope()

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = { Text("Blocked Artists") },
          navigationIcon = {
            IconButton(onClick = navController::navigateUp) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
              scrolledContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
        AppleHairlineDivider()
      }
    },
  ) { padding ->
    val playerBottomPadding =
      LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
    val bottomPadding = maxOf(padding.calculateBottomPadding(), playerBottomPadding)

    if (blockedArtists.isEmpty()) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.fillMaxSize()
            .padding(top = padding.calculateTopPadding(), bottom = bottomPadding),
      ) {
        EmptyPlaceholder(
          icon = R.drawable.artist,
          text = "No blocked artists",
        )
      }
    } else {
      val list = blockedArtists.toList()
      LazyColumn(
        contentPadding =
          PaddingValues(
            top = padding.calculateTopPadding(),
            bottom = bottomPadding + 16.dp,
          ),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(list.size, key = { list[it] }) { index ->
          val entry = list[index]
          val id = entry.substringBefore("||")
          val name = if (entry.contains("||")) entry.substringAfter("||") else "Unknown Artist"

          Column {
            ListItem(
              colors = ListItemDefaults.colors(containerColor = Color.Transparent),
              headlineContent = { Text(name, style = MaterialTheme.typography.titleMedium) },
              supportingContent = { Text("ID: $id", style = MaterialTheme.typography.bodySmall) },
              trailingContent = {
                OutlinedButton(
                  onClick = {
                    coroutineScope.launch {
                      context.dataStore.edit { prefs ->
                        val current = prefs[BlockedArtistsKey] ?: emptySet()
                        prefs[BlockedArtistsKey] = current - entry
                      }
                    }
                  },
                ) {
                  Text("Unblock")
                }
              },
            )
            if (index < list.lastIndex) {
              AppleHairlineDivider(startIndent = 16.dp)
            }
          }
        }
      }
    }
  }
}
