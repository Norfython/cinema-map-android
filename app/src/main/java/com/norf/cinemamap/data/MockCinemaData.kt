package com.norf.cinemamap.data
import com.norf.cinemamap.model.*
import com.norf.cinemamap.map.MapGeometry
object MockCinemaData {
 fun create(): List<Seat> = ('A'..'K').flatMap { row ->
  val type=when(row) { in 'A'..'D' -> SeatType.STANDARD; in 'E'..'I' -> SeatType.VIP; else -> SeatType.COUPLE }
  (1..if(type==SeatType.COUPLE) 9 else 18).map { number ->
   val status=when {
    row in "AF" && number<=6 -> SeatStatus.LOCKED
    row in "BG" && number<=12 || row in "JK" && number<=6 -> SeatStatus.BOOKED
    else -> SeatStatus.AVAILABLE
   }
   Seat("$row"+number.toString().padStart(2,'0'),row,number,type,status,
    when(type) { SeatType.STANDARD -> 80000; SeatType.VIP -> 120000; SeatType.COUPLE -> 160000 }, MapGeometry.seatBounds(row,number,type))
  }
 }
}
