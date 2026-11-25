package com.norf.cinemamap
import androidx.lifecycle.SavedStateHandle
import com.norf.cinemamap.ui.*
import com.norf.cinemamap.model.*
import org.junit.Assert.*
import org.junit.Test
class CinemaViewModelTest {
 @Test fun selectionTotalsAndAvailability() {
  val vm=CinemaViewModel(SavedStateHandle())
  vm.toggleSeat("A01"); vm.toggleSeat("B01"); assertTrue(vm.uiState.value.selectedIds.isEmpty())
  vm.toggleSeat("G14"); vm.toggleSeat("G15")
  assertEquals(240000L,vm.uiState.value.totalVnd); assertEquals(2,vm.uiState.value.capacity)
  vm.toggleSeat("G14"); assertEquals(setOf("G15"),vm.uiState.value.selectedIds)
  vm.clearSelection(); vm.toggleSeat("J07"); assertEquals(2,vm.uiState.value.capacity); assertEquals(160000L,vm.uiState.value.totalVnd)
 }
 @Test fun removalFilterAndRepeatedFocus() {
  val vm=CinemaViewModel(SavedStateHandle())
  vm.toggleSeat("G15"); vm.setFilter(SeatFilter(SeatType.STANDARD))
  vm.toggleSeat("G14"); assertEquals(setOf("G15"),vm.uiState.value.selectedIds)
  vm.focusSeat("G15"); val first=vm.uiState.value.focusRequest
  vm.focusSeat("G15"); assertTrue(vm.uiState.value.focusRequest>first)
  vm.removeSeat("unknown"); assertEquals(120000L,vm.uiState.value.totalVnd)
  vm.toggleSeat("G15"); assertEquals(0L,vm.uiState.value.totalVnd)
  vm.clearFilter(); vm.toggleSeat("G14"); vm.toggleSeat("G15")
  ('1'..'9').forEach { vm.toggleSeat("H0$it") }; vm.toggleSeat("H10")
  assertEquals(1440000L,vm.uiState.value.totalVnd)
  vm.removeSeat("G14"); assertEquals(1320000L,vm.uiState.value.totalVnd)
  vm.clearSelection(); assertTrue(vm.uiState.value.selectedSeats.isEmpty())
 }
}
