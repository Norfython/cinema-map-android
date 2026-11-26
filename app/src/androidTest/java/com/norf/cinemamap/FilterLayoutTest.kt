package com.norf.cinemamap

import android.content.pm.ActivityInfo
import android.os.SystemClock
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.norf.cinemamap.model.*
import com.norf.cinemamap.ui.CinemaViewModel
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FilterLayoutTest {
 private fun settle() { SystemClock.sleep(500); InstrumentationRegistry.getInstrumentation().waitForIdleSync() }
 @Test fun narrowFilterKeepsRoomForFullStatusAndDoesNotReflowOnSelection() {
  ActivityScenario.launch(MainActivity::class.java).use { scenario ->
   scenario.onActivity { it.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }; settle()
   scenario.onActivity { a ->
    val bar=a.findViewById<View>(R.id.filterBar)
    val width=(320*a.resources.displayMetrics.density).toInt()
    fun measure() { bar.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED)); bar.layout(0,0,width,bar.measuredHeight) }
    measure()
    val status=a.findViewById<TextView>(R.id.filterStatus)
    val required=status.paint.measureText(a.getString(R.string.status_all_label))+status.compoundPaddingLeft+status.compoundPaddingRight
    assertTrue("Full status label needs $required pixels, got ${status.width}",status.width>=required)
    val height=bar.measuredHeight; val top=status.top
    status.setText(R.string.status_locked_label); measure()
    assertEquals(height,bar.measuredHeight); assertEquals(top,status.top)
   }
  }
 }
 @Test fun landscapeEmptyFilterFeedbackStaysInOneTouchRow() {
  ActivityScenario.launch(MainActivity::class.java).use { scenario ->
   scenario.onActivity { it.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }; settle()
   scenario.onActivity { a ->
    val vm=ViewModelProvider(a)[CinemaViewModel::class.java]
    vm.toggleSeat("G14"); vm.toggleSeat("G15")
    vm.setFilter(SeatFilter(SeatType.COUPLE,SeatStatus.LOCKED))
   }; settle()
   scenario.onActivity { a ->
    val feedback=a.findViewById<View>(R.id.filterFeedback)
    val message=a.findViewById<TextView>(R.id.filterMessage)
    assertEquals("Feedback must remain one line",1,message.layout.lineCount)
    assertTrue("Feedback row grew: ${feedback.height}",feedback.height<=(48*a.resources.displayMetrics.density).toInt())
    val state=ViewModelProvider(a)[CinemaViewModel::class.java].uiState.value
    assertEquals(240000L,state.totalVnd); assertEquals(0,state.matchingSeats.size)
   }
  }
 }
}
