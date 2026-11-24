package com.norf.cinemamap.map
import com.norf.cinemamap.model.*
object MapGeometry {
 const val WORLD_WIDTH = 808f
 const val WORLD_HEIGHT = 624f
 val worldBounds = WorldRect(0f,0f,WORLD_WIDTH,WORLD_HEIGHT)
 private val rowY = floatArrayOf(112f,152f,192f,232f,300f,340f,380f,420f,460f,528f,568f)
 fun seatBounds(row: Char, number: Int, type: SeatType): WorldRect {
  require(row in 'A'..'K')
  val couple = type == SeatType.COUPLE
  val perBlock = if(couple) 3 else 6
  require(number in 1..perBlock*3)
  val index=number-1
  val x=24f+(index/perBlock)*264f+(index%perBlock)*(if(couple) 80f else 40f)
  val y=rowY[row-'A']
  return WorldRect(x,y,x+(if(couple) 72f else 32f),y+32f)
 }
 fun centralZoneBounds(seats: List<Seat>): WorldRect {
  val zone=seats.filter { it.row in 'E'..'H' && it.number in 7..12 }
  require(zone.size==24) { "Central zone requires all 24 seats" }
  return WorldRect(zone.minOf { it.bounds.left },zone.minOf { it.bounds.top },zone.maxOf { it.bounds.right },zone.maxOf { it.bounds.bottom })
 }
}
