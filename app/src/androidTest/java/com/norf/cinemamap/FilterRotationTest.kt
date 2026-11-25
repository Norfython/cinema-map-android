package com.norf.cinemamap
import android.content.pm.ActivityInfo
import android.os.SystemClock
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import com.norf.cinemamap.ui.CinemaViewModel
import com.norf.cinemamap.model.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
@RunWith(AndroidJUnit4::class)
class FilterRotationTest {
 private fun settle() { SystemClock.sleep(450); InstrumentationRegistry.getInstrumentation().waitForIdleSync() }
 @Test fun emptyFilterAndLegendKeepSelection() {
  ActivityScenario.launch(MainActivity::class.java).use { scenario ->
   scenario.onActivity { a -> val vm=ViewModelProvider(a)[CinemaViewModel::class.java]; vm.toggleSeat("G14"); vm.toggleSeat("G15") }
   onView(withId(R.id.filterCouple)).perform(click())
   onView(withId(R.id.filterStatus)).perform(click())
   onView(withText(R.string.status_locked_label)).perform(click())
   scenario.onActivity { a ->
    val vm=ViewModelProvider(a)[CinemaViewModel::class.java]
    assertEquals(0,vm.uiState.value.matchingSeats.size); assertEquals(240000L,vm.uiState.value.totalVnd); assertEquals(2,vm.uiState.value.outsideFilterCount)
    assertEquals(View.VISIBLE,a.findViewById<View>(R.id.filterFeedback).visibility)
    a.findViewById<View>(R.id.resetView).performClick()
   }
   onView(withId(R.id.legendButton)).perform(click())
   onView(withText(R.string.legend_title)).check(matches(isDisplayed()))
   onView(withText(R.string.close_legend)).perform(click())
   onView(withId(R.id.legendButton)).perform(click())
   scenario.recreate(); settle()
   onView(withId(R.id.clearFilter)).perform(click())
   scenario.onActivity { a -> val vm=ViewModelProvider(a)[CinemaViewModel::class.java]; assertEquals(180,vm.uiState.value.matchingSeats.size); assertEquals(240000L,vm.uiState.value.totalVnd) }
  }
 }
 @Test fun rotationAndRecreationRetainFiltersSheetAndScroll() {
  ActivityScenario.launch(MainActivity::class.java).use { scenario ->
   scenario.onActivity { a ->
    val vm=ViewModelProvider(a)[CinemaViewModel::class.java]
    vm.toggleSeat("G14"); vm.toggleSeat("G15"); (1..10).forEach { vm.toggleSeat("H"+it.toString().padStart(2,'0')) }
    vm.setFilter(SeatFilter(SeatType.COUPLE,SeatStatus.LOCKED))
    a.findViewById<View>(R.id.sheetToggle).performClick()
   }
   settle()
   scenario.onActivity { a -> a.findViewById<RecyclerView>(R.id.selectedSeats).scrollToPosition(11) }
   settle()
   scenario.onActivity { a ->
    val list=a.findViewById<RecyclerView>(R.id.selectedSeats)
    val state=ViewModelProvider(a)[CinemaViewModel::class.java].uiState.value
    val position=(list.layoutManager as LinearLayoutManager).findFirstVisibleItemPosition()
    assertTrue("Before recreation: position=$position,expanded=${state.sheetExpanded},height=${list.height},visibility=${list.visibility}",position>=7)
   }
   scenario.recreate(); settle()
   scenario.onActivity { a ->
    val list=a.findViewById<RecyclerView>(R.id.selectedSeats)
    val position=(list.layoutManager as LinearLayoutManager).findFirstVisibleItemPosition()
    val state=ViewModelProvider(a)[CinemaViewModel::class.java].uiState.value
    assertTrue("After recreation: position=$position,expanded=${state.sheetExpanded},height=${list.height},visibility=${list.visibility}",position>=7)
   }
   for(orientation in listOf(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)) {
    scenario.onActivity { it.requestedOrientation=orientation }; settle()
    scenario.onActivity { a ->
     val state=ViewModelProvider(a)[CinemaViewModel::class.java].uiState.value
     assertEquals(12,state.selectedIds.size); assertEquals(1440000L,state.totalVnd); assertTrue(state.sheetExpanded)
     assertEquals(SeatFilter(SeatType.COUPLE,SeatStatus.LOCKED),state.filter)
     assertEquals(0,state.matchingSeats.size)
     assertEquals(12,a.findViewById<RecyclerView>(R.id.selectedSeats).adapter!!.itemCount)
     val toggle=a.findViewById<View>(R.id.sheetToggle)
     val touch=android.graphics.Rect(); toggle.getGlobalVisibleRect(touch)
     assertTrue("Sheet toggle target clipped: $touch",touch.height()>=(48*a.resources.displayMetrics.density).toInt())
     val map=a.findViewById<View>(R.id.cinemaMap); val mapPosition=IntArray(2); val sheetPosition=IntArray(2)
     map.getLocationInWindow(mapPosition); a.findViewById<View>(R.id.selectionSheet).getLocationInWindow(sheetPosition)
     val root=a.findViewById<View>(R.id.main)
     assertTrue("Map covered: mapY=${mapPosition[1]},sheetY=${sheetPosition[1]},rootH=${root.height},padding=${root.paddingTop}/${root.paddingBottom},sheetH=${a.findViewById<View>(R.id.selectionSheet).height}",sheetPosition[1]-mapPosition[1]>=(48*a.resources.displayMetrics.density).toInt())
     val total=a.findViewById<TextView>(R.id.totalPrice)
     assertEquals("1.440.000\u0111",total.text.toString())
     assertEquals("Total wrapped",1,total.layout.lineCount)
     val totalRect=android.graphics.Rect()
     assertTrue("Total clipped",total.getGlobalVisibleRect(totalRect) && totalRect.height()>=total.height)
    }
   }
  }
 }
}
