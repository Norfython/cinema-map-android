package com.norf.cinemamap
import com.norf.cinemamap.data.MockCinemaData
import com.norf.cinemamap.map.MapGeometry
import org.junit.Assert.*
import org.junit.Test
class MapGeometryTest {
 @Test fun boundsAndAisles() {
  val seats=MockCinemaData.create()
  seats.forEach { s ->
   val b=s.bounds
   assertTrue(b.left>=0 && b.top>=0 && b.right<=808 && b.bottom<=624)
   assertTrue(b.right<=256 || b.left>=288); assertTrue(b.right<=520 || b.left>=552)
   seats.filter { it.id!=s.id }.forEach { o -> assertFalse(b.left<o.bounds.right && b.right>o.bounds.left && b.top<o.bounds.bottom && b.bottom>o.bounds.top) }
  }
  ('A'..'K').forEach { r ->
   val row=seats.filter { it.row==r }; val n=row.size/3
   row.chunked(n).forEachIndexed { i, block -> assertEquals(24f+i*264,block.first().bounds.left); assertEquals(256f+i*264,block.last().bounds.right) }
  }
 }
 @Test fun centralZoneContainsExactly24Seats() {
  val seats=MockCinemaData.create(); val b=MapGeometry.centralZoneBounds(seats)
  assertEquals(seats.filter { it.row in 'E'..'H' && it.number in 7..12 }.map { it.id }, seats.filter { it.bounds.left>=b.left && it.bounds.right<=b.right && it.bounds.top>=b.top && it.bounds.bottom<=b.bottom }.map { it.id })
  assertEquals(288f,b.left); assertEquals(452f,b.bottom)
 }
}
