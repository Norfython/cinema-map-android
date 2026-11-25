package com.norf.cinemamap
import android.graphics.Rect
import android.view.View
import android.widget.TextView
import android.os.SystemClock
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.ViewModelProvider
import com.norf.cinemamap.ui.CinemaViewModel
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
@RunWith(AndroidJUnit4::class)
class SheetLayoutTest {
 @Test fun collapsedFooterIsFullyVisible() {
  ActivityScenario.launch(MainActivity::class.java).use { scenario ->
   InstrumentationRegistry.getInstrumentation().waitForIdleSync()
   scenario.onActivity { activity ->
    val model=ViewModelProvider(activity)[CinemaViewModel::class.java]
    model.toggleSeat("G14"); model.toggleSeat("G15")
   }
   InstrumentationRegistry.getInstrumentation().waitForIdleSync()
   scenario.onActivity { activity ->
    val root=activity.findViewById<View>(R.id.main)
    val sheet=activity.findViewById<View>(R.id.selectionSheet)
    val content=activity.findViewById<View>(R.id.sheetContent)
    val total=activity.findViewById<TextView>(R.id.totalPrice)
    assertEquals("240.000\u0111",total.text.toString())
    val summary=activity.findViewById<TextView>(R.id.selectionSummary)
    assertTrue("Summary clipped: height=${summary.height},line=${summary.lineHeight}",summary.height>=summary.lineHeight+summary.compoundPaddingTop+summary.compoundPaddingBottom)
    val rect=Rect(); val visible=total.getGlobalVisibleRect(rect)
    assertTrue("root=${root.height},padding=${root.paddingBottom},sheetTop=${sheet.top},sheetHeight=${sheet.height},content=${content.height},total=${total.height},rect=$rect",visible && rect.height()>=total.height)
   }
  }
 }
 @Test fun expandedListRemovesAndFocusesWithoutChangingOtherSeats() {
  ActivityScenario.launch(MainActivity::class.java).use { scenario ->
   val instrumentation=InstrumentationRegistry.getInstrumentation()
   instrumentation.waitForIdleSync()
   scenario.onActivity { activity ->
    val model=ViewModelProvider(activity)[CinemaViewModel::class.java]
    model.toggleSeat("G14"); model.toggleSeat("G15")
    (1..10).forEach { model.toggleSeat("H"+it.toString().padStart(2,'0')) }
    activity.findViewById<View>(R.id.sheetToggle).performClick()
   }
   SystemClock.sleep(500); instrumentation.waitForIdleSync()
   scenario.onActivity { activity ->
    assertEquals("1.440.000\u0111",activity.findViewById<TextView>(R.id.totalPrice).text.toString())
    val list=activity.findViewById<RecyclerView>(R.id.selectedSeats)
    assertEquals(12,list.adapter!!.itemCount)
    val first=list.findViewHolderForAdapterPosition(0) ?: error("First selected row is missing")
    first.itemView.findViewById<View>(R.id.removeSeat).performClick()
   }
   instrumentation.waitForIdleSync()
   SystemClock.sleep(150)
   scenario.onActivity { activity ->
    val model=ViewModelProvider(activity)[CinemaViewModel::class.java]
    assertFalse("G14" in model.uiState.value.selectedIds)
    assertEquals("1.320.000\u0111",activity.findViewById<TextView>(R.id.totalPrice).text.toString())
    val list=activity.findViewById<RecyclerView>(R.id.selectedSeats)
    list.findViewHolderForAdapterPosition(0)!!.itemView.findViewById<View>(R.id.seatDetails).performClick()
    val sequence=model.uiState.value.focusRequest
    list.findViewHolderForAdapterPosition(0)!!.itemView.findViewById<View>(R.id.seatDetails).performClick()
    assertEquals("G15",model.uiState.value.focusedSeatId); assertEquals(sequence+1,model.uiState.value.focusRequest)
    list.scrollToPosition(10)
   }
   SystemClock.sleep(150); instrumentation.waitForIdleSync()
   scenario.onActivity { activity ->
    val list=activity.findViewById<RecyclerView>(R.id.selectedSeats)
    val last=list.findViewHolderForAdapterPosition(10) ?: error("Last selected row is not scrollable")
    last.itemView.findViewById<View>(R.id.removeSeat).performClick()
   }
   instrumentation.waitForIdleSync()
   scenario.onActivity { activity ->
    val model=ViewModelProvider(activity)[CinemaViewModel::class.java]
    assertFalse("H10" in model.uiState.value.selectedIds)
    activity.findViewById<View>(R.id.clearSelection).performClick()
   }
   instrumentation.waitForIdleSync()
   scenario.onActivity { activity -> assertEquals("0\u0111",activity.findViewById<TextView>(R.id.totalPrice).text.toString()) }
  }
 }
}
