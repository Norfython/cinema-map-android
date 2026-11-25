package com.norf.cinemamap
import com.norf.cinemamap.data.MockCinemaData
import com.norf.cinemamap.map.*
import com.norf.cinemamap.model.*
import org.junit.Assert.*
import org.junit.Test
class SeatHitTesterTest {
 private val seats=MockCinemaData.create()
 private val hit=SeatHitTester(seats)
 @Test fun centersResolveAllSeats() { seats.forEach { assertEquals(it,hit.hitTest(it.bounds.centerX,it.bounds.centerY)) } }
 @Test fun gapsAndRoundedCornersAreEmpty() {
  assertNull(hit.hitTest(270f,120f)); assertNull(hit.hitTest(59f,120f))
  val s=seats.first { it.id=="G14" }; assertNull(hit.hitTest(s.bounds.left,s.bounds.top))
  assertEquals(s,hit.hitTest(s.bounds.left+1,s.bounds.top+22))
  val couple=seats.first { it.id=="J07" }; assertEquals(couple,hit.hitTest(couple.bounds.left+55,couple.bounds.top+16))
 }
 @Test fun transformedCoordinates() {
  val t=ViewportTransform(MapGeometry.worldBounds); t.setViewport(WorldRect(0f,0f,400f,300f)); t.zoomTo(2f,200f,150f); t.panBy(-150f,-200f)
  val s=seats.first { it.id=="G15" }; val p=t.worldToScreen(s.bounds.centerX,s.bounds.centerY); val w=t.screenToWorld(p.x,p.y)
  assertEquals(s,hit.hitTest(w.x,w.y))
 }
}
