package com.norf.cinemamap.map
import com.norf.cinemamap.model.*
import kotlin.math.abs
import kotlin.math.max

/** Union of the same rounded back, cushion and VIP arms used by the renderer. */
class SeatHitTester(private val seats: List<Seat>) {
 fun hitTest(worldX: Float,worldY: Float): Seat? = seats.firstOrNull { seat ->
  val x=worldX-seat.bounds.left; val y=worldY-seat.bounds.top; val w=seat.bounds.width
  fun rounded(l: Float,t: Float,r: Float,b: Float,radius: Float): Boolean {
   if(x<l || x>r || y<t || y>b) return false
   val dx=max(abs(x-(l+r)/2)-(r-l)/2+radius,0f)
   val dy=max(abs(y-(t+b)/2)-(b-t)/2+radius,0f)
   return dx*dx+dy*dy<=radius*radius
  }
  rounded(2f,1f,w-2,29f,if(seat.type==SeatType.VIP) 7f else 4f) ||
   rounded(1f,25f,w-1,31f,3f) || (seat.type==SeatType.VIP &&
   (rounded(0.5f,18.5f,3.5f,29f,1f) || rounded(28.5f,18.5f,31.5f,29f,1f)))
 }
}
