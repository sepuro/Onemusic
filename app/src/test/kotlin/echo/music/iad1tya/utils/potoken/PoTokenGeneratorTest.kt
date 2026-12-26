package echo.music.iad1tya.utils.potoken

import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [33])
class PoTokenGeneratorTest {

  @Test
  fun getWebClientPoTokenOnMainThreadReturnsNullWithoutDeadlocking() {
    val generator = PoTokenGenerator()
    try {
      val result = generator.getWebClientPoToken(videoId = "vid123", sessionId = "sess123")
      assertNull(result)
    } finally {
      generator.close()
    }
  }

  @Test
  fun getWebClientPoTokenOnBackgroundThreadReturnsNullWhenCipherNotInitialized() {
    val generator = PoTokenGenerator()
    var result: PoTokenResult? = PoTokenResult(playerRequestPoToken = "sentinel", streamingDataPoToken = "sentinel")
    var failure: Throwable? = null
    try {
      val thread = Thread {
        try {
          result = generator.getWebClientPoToken(videoId = "vid123", sessionId = "sess123")
        } catch (t: Throwable) {
          failure = t
        }
      }
      thread.start()
      thread.join()
      assertNull(failure)
      assertNull(result)
    } finally {
      generator.close()
    }
  }
}
