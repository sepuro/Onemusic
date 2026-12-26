package echo.music.iad1tya.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class BottomSheetStateTest {
  private val clock = BroadcastFrameClock()
  private var frame = 0L

  private fun TestScope.frames(count: Int) {
    repeat(count) {
      runCurrent()
      frame += 16_000_000L
      clock.sendFrame(frame)
      runCurrent()
    }
  }

  private suspend fun open(scope: CoroutineScope): BottomSheetState {
    var anchor = collapsedAnchor
    val animatable = Animatable(0.dp, Dp.VectorConverter)
    animatable.updateBounds(0.dp, 800.dp)
    animatable.snapTo(140.dp)
    return BottomSheetState(
      draggableState = DraggableState {},
      coroutineScope = scope,
      animatable = animatable,
      anchor = { anchor },
      onAnchorChanged = { anchor = it },
      initialDismissedBound = 0.dp,
      initialExpandedBound = 800.dp,
      initialCollapsedBound = 140.dp,
    )
  }

  @Test
  fun aSongArrivingWhileThePlayerIsBeingDismissedBringsItBack() = runTest {
    val scope = CoroutineScope(StandardTestDispatcher(testScheduler) + clock)
    val state = open(scope)
    assertFalse(state.isDismissedOrDismissing)

    state.dismiss()
    frames(4)
    assertTrue("still moving: ${state.value}", state.value > 0.dp && state.value < 140.dp)
    assertFalse(state.isDismissed)
    assertTrue(state.isDismissedOrDismissing)

    state.collapseSoft()
    frames(200)
    assertEquals(140.dp, state.value)
    assertFalse(state.isDismissedOrDismissing)
    scope.cancel()
  }

  @Test
  fun aDismissedPlayerStaysDismissed() = runTest {
    val scope = CoroutineScope(StandardTestDispatcher(testScheduler) + clock)
    val state = open(scope)
    state.dismiss()
    frames(200)
    assertEquals(0.dp, state.value)
    assertTrue(state.isDismissed && state.isDismissedOrDismissing)
    scope.cancel()
  }

  private suspend fun openAt(
    scope: CoroutineScope,
    value: Dp,
    dismissedBound: Dp = 0.dp,
    collapsedBound: Dp = 140.dp,
    expandedBound: Dp = 800.dp,
  ): BottomSheetState {
    var anchor = collapsedAnchor
    val animatable = Animatable(dismissedBound, Dp.VectorConverter)
    animatable.updateBounds(dismissedBound, expandedBound)
    animatable.snapTo(value)
    return BottomSheetState(
      draggableState = DraggableState {},
      coroutineScope = scope,
      animatable = animatable,
      anchor = { anchor },
      onAnchorChanged = { anchor = it },
      initialDismissedBound = dismissedBound,
      initialExpandedBound = expandedBound,
      initialCollapsedBound = collapsedBound,
    )
  }

  @Test
  fun performFlingUsesTrueMidpointsForCollapseExpandAndDismiss() = runTest {
    val scope = CoroutineScope(StandardTestDispatcher(testScheduler) + clock)

    val belowExpandMidpoint = openAt(scope, value = 450.dp)
    belowExpandMidpoint.performFling(velocity = 0f, onDismiss = null)
    frames(200)
    assertEquals(140.dp, belowExpandMidpoint.value)

    val aboveExpandMidpoint = openAt(scope, value = 490.dp)
    aboveExpandMidpoint.performFling(velocity = 0f, onDismiss = null)
    frames(200)
    assertEquals(800.dp, aboveExpandMidpoint.value)

    var dismissed = false
    val belowDismissMidpoint =
      openAt(scope, value = 80.dp, dismissedBound = 40.dp, collapsedBound = 140.dp)
    belowDismissMidpoint.performFling(velocity = 0f, onDismiss = { dismissed = true })
    frames(200)
    assertTrue(dismissed)
    assertEquals(40.dp, belowDismissMidpoint.value)

    scope.cancel()
  }
}
