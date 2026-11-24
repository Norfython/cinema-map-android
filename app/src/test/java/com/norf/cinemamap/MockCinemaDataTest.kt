package com.norf.cinemamap
import com.norf.cinemamap.data.MockCinemaData
import com.norf.cinemamap.model.*
import org.junit.Assert.*
import org.junit.Test
class MockCinemaDataTest {
 @Test fun deterministicInventory() {
  val seats = MockCinemaData.create()
  assertEquals(seats, MockCinemaData.create())
  assertEquals(180, seats.size); assertEquals(180, seats.map { it.id }.toSet().size)
  assertEquals(listOf(72,90,18), SeatType.entries.map { t -> seats.count { it.type == t } })
  assertEquals(listOf(132,36,12), SeatStatus.entries.map { t -> seats.count { it.baseStatus == t } })
  assertEquals(198, seats.sumOf { it.capacity })
  assertEquals(0, seats.count { SeatFilter(SeatType.COUPLE, SeatStatus.LOCKED).matches(it) })
  assertEquals(240000, seats.filter { it.id in setOf("G14","G15") }.sumOf { it.priceVnd })
  seats.forEach { assertEquals(when(it.type) { SeatType.STANDARD -> 80000; SeatType.VIP -> 120000; SeatType.COUPLE -> 160000 }, it.priceVnd) }
 }
 @Test fun exactStatusesAndCombinedFilter() {
  val seats=MockCinemaData.create()
  fun ids(rows: String, count: Int)=rows.flatMap { row -> (1..count).map { row.toString()+it.toString().padStart(2,'0') } }.toSet()
  assertEquals(ids("AF",6),seats.filter { it.baseStatus==SeatStatus.LOCKED }.map { it.id }.toSet())
  assertEquals(ids("BG",12)+ids("JK",6),seats.filter { it.baseStatus==SeatStatus.BOOKED }.map { it.id }.toSet())
  assertEquals(18,seats.count { it.type==SeatType.VIP && it.baseStatus!=SeatStatus.AVAILABLE })
  assertEquals(72,seats.count { SeatFilter(SeatType.VIP,SeatStatus.AVAILABLE).matches(it) })
  assertEquals(180,seats.count { SeatFilter().matches(it) })
 }
}
