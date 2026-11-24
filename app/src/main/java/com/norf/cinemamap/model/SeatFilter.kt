package com.norf.cinemamap.model
data class SeatFilter(val type: SeatType? = null, val status: SeatStatus? = null) {
 fun matches(seat: Seat) = (type == null || type == seat.type) && (status == null || status == seat.baseStatus)
}
