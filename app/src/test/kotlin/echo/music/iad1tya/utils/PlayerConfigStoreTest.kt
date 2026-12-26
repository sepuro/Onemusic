package echo.music.iad1tya.utils

import echo.music.iad1tya.utils.cipher.PlayerConfigParser
import echo.music.iad1tya.utils.cipher.PlayerConfigStore
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PlayerConfigStoreTest {

  @get:Rule val tempFolder = TemporaryFolder()

  private lateinit var cacheDir: File

  @Before
  fun setUp() {
    cacheDir = tempFolder.newFolder("cipher_cache")
    PlayerConfigStore.cacheDirForTest = cacheDir
    PlayerConfigStore.setTableForTest(emptyMap())
    PlayerConfigStore.armForcedCooldownForTest(0L)
    PlayerConfigStore.armRejectionCooldownForTest(0L)
  }

  @After
  fun tearDown() {
    PlayerConfigStore.cacheDirForTest = null
    PlayerConfigStore.setTableForTest(emptyMap())
    PlayerConfigStore.armForcedCooldownForTest(0L)
    PlayerConfigStore.armRejectionCooldownForTest(0L)
  }

  @Test
  fun applyCachedOverlayMergesFaradayAndZemerWithZemerWinning() {
    val faradayJson =
      """
      {
        "schemaVersion": 1,
        "players": {
          "11111111": { "sig": "aa(1,2,INPUT)", "nClass": "FA", "sts": 20600 },
          "22222222": { "sig": "bb(3,4,INPUT)", "nClass": "FB", "sts": 20601 }
        }
      }
      """
        .trimIndent()
    val zemerJson =
      """
      {
        "schemaVersion": 1,
        "players": {
          "22222222": { "sig": "cc(5,6,INPUT)", "nClass": "ZB", "sts": 20699 },
          "e03ac44d": { "sig": "dd(7,8,INPUT)", "nClass": "ZC", "sts": 20700 }
        }
      }
      """
        .trimIndent()

    PlayerConfigStore.writeAtomic(File(cacheDir, "configs_faraday_v2.json"), faradayJson)
    PlayerConfigStore.writeAtomic(File(cacheDir, "configs_faraday_v2.meta"), "etag-f\n1000")
    PlayerConfigStore.writeAtomic(File(cacheDir, "configs_zemer_v2.json"), zemerJson)
    PlayerConfigStore.writeAtomic(File(cacheDir, "configs_zemer_v2.meta"), "etag-z\n2000")

    PlayerConfigStore.applyCachedOverlay()

    assertNotNull(PlayerConfigStore.get("11111111"))
    assertEquals(20600, PlayerConfigStore.get("11111111")?.signatureTimestamp)
    assertEquals(20699, PlayerConfigStore.get("22222222")?.signatureTimestamp)
    assertEquals("cc(5,6,INPUT)", PlayerConfigStore.get("22222222")?.sigJsExpression)
    assertEquals(20700, PlayerConfigStore.get("e03ac44d")?.signatureTimestamp)
  }

  @Test
  fun corruptFaradayCacheIsDeletedWithoutDroppingValidZemerCache() {
    val faradayFile = File(cacheDir, "configs_faraday_v2.json")
    val faradayMeta = File(cacheDir, "configs_faraday_v2.meta")
    val zemerJson =
      """
      {
        "schemaVersion": 1,
        "players": {
          "e03ac44d": { "sig": "dd(7,8,INPUT)", "nClass": "ZC", "sts": 20700 }
        }
      }
      """
        .trimIndent()

    PlayerConfigStore.writeAtomic(faradayFile, "{not valid json")
    PlayerConfigStore.writeAtomic(faradayMeta, "etag-f\n1000")
    PlayerConfigStore.writeAtomic(File(cacheDir, "configs_zemer_v2.json"), zemerJson)
    PlayerConfigStore.writeAtomic(File(cacheDir, "configs_zemer_v2.meta"), "etag-z\n2000")

    PlayerConfigStore.applyCachedOverlay()

    assertFalse(faradayFile.exists())
    assertFalse(faradayMeta.exists())
    assertEquals(20700, PlayerConfigStore.get("e03ac44d")?.signatureTimestamp)
  }

  @Test
  fun applyRemoteUpdatesMemoryBumpsEpochAndSurvivesOverlayReload() {
    val body =
      """
      {
        "schemaVersion": 1,
        "players": {
          "abcd1234": { "sig": "xy(9,10,INPUT)", "nClass": "NX", "sts": 20710 }
        }
      }
      """
        .trimIndent()
    val parsed = (PlayerConfigParser.parse(body) as PlayerConfigParser.ParseResult.Success).configs
    val epochBefore = PlayerConfigStore.configEpoch

    val changed = PlayerConfigStore.applyRemote(parsed, body, "etag-merged")

    assertTrue(changed)
    assertEquals(epochBefore + 1, PlayerConfigStore.configEpoch)
    assertTrue(File(cacheDir, "configs_merged_v2.json").exists())
    assertTrue(File(cacheDir, "configs_merged_v2.meta").exists())

    PlayerConfigStore.setTableForTest(emptyMap())
    assertNull(PlayerConfigStore.get("abcd1234"))

    PlayerConfigStore.applyCachedOverlay()
    assertEquals(20710, PlayerConfigStore.get("abcd1234")?.signatureTimestamp)
  }

  @Test
  fun corruptSingleCacheDeletesCacheAndMetaTogether() {
    val cacheFile = File(cacheDir, "configs_merged_v2.json")
    val metaFile = File(cacheDir, "configs_merged_v2.meta")
    PlayerConfigStore.writeAtomic(cacheFile, "corrupt")
    PlayerConfigStore.writeAtomic(metaFile, "etag\n12345")

    PlayerConfigStore.applyCachedOverlay()

    assertFalse(cacheFile.exists())
    assertFalse(metaFile.exists())
    assertTrue(PlayerConfigStore.knownHashes().isEmpty())
  }

  @Test
  fun cooldownsAreIndependentAndIgnoreBackwardClockSkew() {
    val now = 1_000_000L
    PlayerConfigStore.armForcedCooldownForTest(now - 1_000L)
    assertTrue(PlayerConfigStore.forcedCooldownActive(now))
    assertFalse(PlayerConfigStore.rejectionCooldownActive(now))

    assertFalse(PlayerConfigStore.withinWindow(now = 500L, stampMs = 1_000L, windowMs = 60_000L))
    assertTrue(PlayerConfigStore.withinWindow(now = 1_500L, stampMs = 1_000L, windowMs = 60_000L))
  }
}
