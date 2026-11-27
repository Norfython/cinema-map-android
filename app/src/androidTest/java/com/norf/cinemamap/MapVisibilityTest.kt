package com.norf.cinemamap

import android.content.pm.ActivityInfo
import android.graphics.Rect
import android.os.SystemClock
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.norf.cinemamap.model.SeatFilter
import com.norf.cinemamap.model.SeatStatus
import com.norf.cinemamap.model.SeatType
import com.norf.cinemamap.ui.CinemaViewModel
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import com.google.android.material.bottomsheet.BottomSheetBehavior
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MapVisibilityTest {
    @Test fun portraitMapRemainsUsableWithEmptyFilterAndExpandedTicket() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
            SystemClock.sleep(500)
            scenario.onActivity { activity ->
                val model = ViewModelProvider(activity)[CinemaViewModel::class.java]
                model.toggleSeat("G14")
                model.toggleSeat("G15")
                model.setFilter(SeatFilter(SeatType.COUPLE, SeatStatus.LOCKED))
                activity.findViewById<View>(R.id.sheetToggle).performClick()
            }
            SystemClock.sleep(700)
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val map = activity.findViewById<View>(R.id.cinemaMap)
                val sheet = activity.findViewById<View>(R.id.selectionSheet)
                val mapPosition = IntArray(2).also(map::getLocationOnScreen)
                val sheetPosition = IntArray(2).also(sheet::getLocationOnScreen)
                val usable = minOf(map.height, sheetPosition[1] - mapPosition[1])
                assertTrue(ViewModelProvider(activity)[CinemaViewModel::class.java].uiState.value.sheetExpanded)
                assertEquals(BottomSheetBehavior.STATE_EXPANDED, BottomSheetBehavior.from(sheet).state)
                val minimum = (48 * activity.resources.displayMetrics.density).toInt()
                assertTrue("Actual map area $usable px is below $minimum px; measured height=${map.height}", usable >= minimum)
            }
            // The expanded ticket may overlay the controls. They must be reachable after collapse.
            scenario.onActivity { it.findViewById<View>(R.id.sheetToggle).performClick() }
            SystemClock.sleep(700)
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val minimum = (48 * activity.resources.displayMetrics.density).toInt()
                val sheetTop = IntArray(2).also(activity.findViewById<View>(R.id.selectionSheet)::getLocationOnScreen)[1]
                for (id in listOf(R.id.legendButton, R.id.resetView)) {
                    val control = activity.findViewById<View>(id)
                    val rect = Rect()
                    assertTrue("Map control $id is clipped", control.getGlobalVisibleRect(rect) && rect.height() >= minimum && rect.bottom <= sheetTop)
                }
            }
        }
    }
}
