package com.norf.cinemamap.model
enum class SeatType { STANDARD, VIP, COUPLE }
enum class SeatStatus { AVAILABLE, BOOKED, LOCKED }
data class Seat(val id: String, val row: Char, val number: Int, val type: SeatType,
 val baseStatus: SeatStatus, val priceVnd: Int, val bounds: WorldRect) {
 val capacity get() = if (type == SeatType.COUPLE) 2 else 1
}
