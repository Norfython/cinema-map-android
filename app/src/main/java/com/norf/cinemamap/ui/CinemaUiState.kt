package com.norf.cinemamap.ui
import com.norf.cinemamap.model.*
import java.text.NumberFormat
import java.util.Locale

data class CinemaUiState(
 val seats: List<Seat>,
 val selectedIds: Set<String> = emptySet(),
 val filter: SeatFilter = SeatFilter(),
 val focusedSeatId: String? = null,
 val sheetExpanded: Boolean = false,
 val focusRequest: Long = 0
) {
 val matchingSeats get() = seats.filter { filter.matches(it) }
 val selectedSeats get() = seats.filter { it.id in selectedIds }
 val capacity get() = selectedSeats.sumOf { it.capacity }
 val totalVnd get() = selectedSeats.sumOf { it.priceVnd.toLong() }
 val outsideFilterCount get() = selectedSeats.count { !filter.matches(it) }
}
fun formatVnd(value: Long): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(value)+"\u0111"
