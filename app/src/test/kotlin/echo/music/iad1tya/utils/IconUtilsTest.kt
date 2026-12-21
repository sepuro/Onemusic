package echo.music.iad1tya.utils

import android.content.ComponentName
import android.content.pm.PackageManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class IconUtilsTest {
  @Test
  fun appIconTypesHaveUniquePersistedValues() {
    val values = AppIconType.entries.map { it.value }
    assertEquals(values.size, values.toSet().size)
    assertEquals(20, AppIconType.GTA_6.value)
  }

  @Test
  fun setIconEnablesOnlySelectedAliasIncludingGta6() {
    val context = RuntimeEnvironment.getApplication()
    val pm = context.packageManager

    val aliases =
      listOf(
        "com.sepuro.onemusic.MainActivityAlias",
        "com.sepuro.onemusic.MainActivityLegacy",
        "com.sepuro.onemusic.MainActivityStatic",
        "com.sepuro.onemusic.MainActivityCat",
        "com.sepuro.onemusic.MainActivityCrazyBlue",
        "com.sepuro.onemusic.MainActivityPookie",
        "com.sepuro.onemusic.MainActivitySky",
        "com.sepuro.onemusic.MainActivityOnemusicCat",
        "com.sepuro.onemusic.MainActivityBillieEilish",
        "com.sepuro.onemusic.MainActivitySabrina",
        "com.sepuro.onemusic.MainActivitySabrina2",
        "com.sepuro.onemusic.MainActivityCraft",
        "com.sepuro.onemusic.MainActivitySadie",
        "com.sepuro.onemusic.MainActivityNeonGlass",
        "com.sepuro.onemusic.MainActivityMillie",
        "com.sepuro.onemusic.MainActivityGta6",
      )

    IconUtils.setIcon(context, AppIconType.GTA_6)

    val gta6Component = ComponentName(context, "com.sepuro.onemusic.MainActivityGta6")
    assertEquals(
      PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
      pm.getComponentEnabledSetting(gta6Component),
    )
    aliases
      .filter { it != "com.sepuro.onemusic.MainActivityGta6" }
      .forEach { other ->
        assertEquals(
          PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
          pm.getComponentEnabledSetting(ComponentName(context, other)),
        )
      }

    IconUtils.setIcon(context, AppIconType.DEFAULT)
    assertEquals(
      PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
      pm.getComponentEnabledSetting(ComponentName(context, "com.sepuro.onemusic.MainActivityAlias")),
    )
    assertEquals(
      PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      pm.getComponentEnabledSetting(gta6Component),
    )
  }
}
