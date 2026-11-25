package com.norf.cinemamap

import android.os.SystemClock
import android.view.MotionEvent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.norf.cinemamap.data.MockCinemaData
import com.norf.cinemamap.map.CinemaMapView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeatInteractionTest {
 @Test fun tapDragCancelAndPinchTransitions() {
  val instrumentation=InstrumentationRegistry.getInstrumentation()
  instrumentation.runOnMainSync {
   val view=CinemaMapView(instrumentation.targetContext)
   val seats=MockCinemaData.create(); view.render(seats); view.layout(0,0,808,624)
   val taps=mutableListOf<String>(); view.onSeatTap={ taps.add(it) }
   val seat=seats.first { it.id=="G14" }; val x=seat.bounds.centerX; val y=seat.bounds.centerY
   var time=SystemClock.uptimeMillis()
   fun event(action: Int,points: List<Pair<Float,Float>>) {
    val properties=points.indices.map { i -> MotionEvent.PointerProperties().apply { id=i; toolType=MotionEvent.TOOL_TYPE_FINGER } }.toTypedArray()
    val coords=points.map { (px,py) -> MotionEvent.PointerCoords().apply { this.x=px; this.y=py; pressure=1f; size=1f } }.toTypedArray()
    val e=MotionEvent.obtain(time,time+50,action,points.size,properties,coords,0,0,1f,1f,0,0,0,0)
    view.onTouchEvent(e); e.recycle(); time+=50
   }
   event(MotionEvent.ACTION_DOWN,listOf(x to y)); event(MotionEvent.ACTION_UP,listOf(x to y))
   assertEquals(listOf("G14"),taps); taps.clear()
   event(MotionEvent.ACTION_DOWN,listOf(x to y)); event(MotionEvent.ACTION_MOVE,listOf((x-90) to y)); event(MotionEvent.ACTION_UP,listOf((x-90) to y))
   assertTrue(taps.isEmpty())
   event(MotionEvent.ACTION_DOWN,listOf(x to y)); event(MotionEvent.ACTION_CANCEL,listOf(x to y)); event(MotionEvent.ACTION_UP,listOf(x to y))
   assertTrue(taps.isEmpty())
   event(MotionEvent.ACTION_DOWN,listOf(200f to 300f))
   event(MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),listOf(200f to 300f,600f to 300f))
   event(MotionEvent.ACTION_MOVE,listOf(120f to 300f,680f to 300f))
   event(MotionEvent.ACTION_POINTER_UP or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),listOf(120f to 300f,680f to 300f))
   event(MotionEvent.ACTION_UP,listOf(120f to 300f))
   assertTrue(taps.isEmpty())
   view.resetView(false)
   event(MotionEvent.ACTION_DOWN,listOf(x to y)); event(MotionEvent.ACTION_UP,listOf(x to y))
   assertEquals(listOf("G14"),taps)
  }
 }
}
