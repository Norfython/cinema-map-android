package com.norf.cinemamap
import androidx.lifecycle.SavedStateHandle
import com.norf.cinemamap.ui.CinemaViewModel
import com.norf.cinemamap.model.*
import org.junit.Assert.*
import org.junit.Test
class FilterRestoreTest {
 @Test fun allFilterCountsAndSelectionRemainIndependent() {
  val vm=CinemaViewModel(SavedStateHandle())
  fun count(type: SeatType?,status: SeatStatus?): Int { vm.setFilter(SeatFilter(type,status)); return vm.uiState.value.matchingSeats.size }
  assertEquals(180,count(null,null)); assertEquals(72,count(SeatType.STANDARD,null)); assertEquals(90,count(SeatType.VIP,null)); assertEquals(18,count(SeatType.COUPLE,null))
  assertEquals(132,count(null,SeatStatus.AVAILABLE)); assertEquals(36,count(null,SeatStatus.BOOKED)); assertEquals(12,count(null,SeatStatus.LOCKED))
  assertEquals(6,count(SeatType.COUPLE,SeatStatus.AVAILABLE)); assertEquals(12,count(SeatType.COUPLE,SeatStatus.BOOKED)); assertEquals(0,count(SeatType.COUPLE,SeatStatus.LOCKED))
  vm.clearFilter(); vm.toggleSeat("G14"); vm.toggleSeat("G15"); vm.setFilter(SeatFilter(SeatType.COUPLE))
  assertEquals(240000L,vm.uiState.value.totalVnd); assertEquals(2,vm.uiState.value.outsideFilterCount)
  vm.focusSeat("G15"); vm.removeSeat("G14"); assertEquals(120000L,vm.uiState.value.totalVnd)
  vm.clearFilter(); assertEquals(setOf("G15"),vm.uiState.value.selectedIds)
 }
 @Test fun savedHandleRestoresValidIdsFilterAndSheet() {
  val handle=SavedStateHandle(mapOf("selectedIds" to arrayListOf("G14","G15","G15","A01","B01","missing"),"filterType" to "COUPLE","filterStatus" to "LOCKED","sheetExpanded" to true))
  val vm=CinemaViewModel(handle)
  assertEquals(setOf("G14","G15"),vm.uiState.value.selectedIds); assertEquals(240000L,vm.uiState.value.totalVnd)
  assertEquals(SeatFilter(SeatType.COUPLE,SeatStatus.LOCKED),vm.uiState.value.filter); assertTrue(vm.uiState.value.sheetExpanded)
  vm.removeSeat("G14"); vm.setFilter(SeatFilter(SeatType.VIP)); vm.setSheetExpanded(false)
  val restored=CinemaViewModel(SavedStateHandle(handle.keys().associateWith { handle.get<Any?>(it) }))
  assertEquals(setOf("G15"),restored.uiState.value.selectedIds); assertEquals(SeatFilter(SeatType.VIP),restored.uiState.value.filter); assertFalse(restored.uiState.value.sheetExpanded)
 }
 @Test fun unknownEnumFallsBackToAll() {
  val vm=CinemaViewModel(SavedStateHandle(mapOf("filterType" to "future","filterStatus" to "future")))
  assertEquals(SeatFilter(),vm.uiState.value.filter)
 }
}
