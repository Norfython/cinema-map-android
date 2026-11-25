package com.norf.cinemamap.ui
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.norf.cinemamap.data.MockCinemaData
import com.norf.cinemamap.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CinemaViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
 private val mutableState=MutableStateFlow(CinemaUiState(MockCinemaData.create()))
 val uiState: StateFlow<CinemaUiState> = mutableState.asStateFlow()
 fun toggleSeat(id: String) {
  val state=mutableState.value
  val seat=state.seats.firstOrNull { it.id==id } ?: return
  if(id in state.selectedIds) removeSeat(id)
  else if(seat.baseStatus==SeatStatus.AVAILABLE && state.filter.matches(seat))
   mutableState.value=state.copy(selectedIds=state.selectedIds+id)
 }
 fun removeSeat(id: String) {
  val state=mutableState.value
  mutableState.value=state.copy(selectedIds=state.selectedIds-id,focusedSeatId=state.focusedSeatId.takeUnless { it==id })
 }
 fun clearSelection() { mutableState.value=mutableState.value.copy(selectedIds=emptySet(),focusedSeatId=null) }
 fun setFilter(filter: SeatFilter) { mutableState.value=mutableState.value.copy(filter=filter) }
 fun clearFilter() = setFilter(SeatFilter())
 fun focusSeat(id: String) {
  val state=mutableState.value
  if(id in state.selectedIds) mutableState.value=state.copy(focusedSeatId=id,focusRequest=state.focusRequest+1)
 }
 fun setSheetExpanded(expanded: Boolean) { mutableState.value=mutableState.value.copy(sheetExpanded=expanded) }
}
