package com.norf.cinemamap.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.norf.cinemamap.data.MockCinemaData
import com.norf.cinemamap.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CinemaViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
 private val seats=MockCinemaData.create()
 private val initialState=CinemaUiState(
  seats=seats,
  selectedIds=savedStateHandle.get<ArrayList<String>>("selectedIds").orEmpty().filter { id -> seats.any { it.id==id && it.baseStatus==SeatStatus.AVAILABLE } }.toSet(),
  filter=SeatFilter(SeatType.entries.firstOrNull { it.name==savedStateHandle.get<String>("filterType") },SeatStatus.entries.firstOrNull { it.name==savedStateHandle.get<String>("filterStatus") }),
  sheetExpanded=savedStateHandle.get<Boolean>("sheetExpanded") ?: false
 )
 private val mutableState=MutableStateFlow(initialState)
 val uiState: StateFlow<CinemaUiState> = mutableState.asStateFlow()
 init { persist(initialState) }
 private fun persist(state: CinemaUiState) {
  savedStateHandle["selectedIds"]=ArrayList(state.selectedSeats.map { it.id })
  savedStateHandle["filterType"]=state.filter.type?.name
  savedStateHandle["filterStatus"]=state.filter.status?.name
  savedStateHandle["sheetExpanded"]=state.sheetExpanded
 }
 private fun publish(state: CinemaUiState) { persist(state); mutableState.value=state }
 fun toggleSeat(id: String) {
  val state=mutableState.value
  val seat=state.seats.firstOrNull { it.id==id } ?: return
  if(id in state.selectedIds) removeSeat(id)
  else if(seat.baseStatus==SeatStatus.AVAILABLE && state.filter.matches(seat)) publish(state.copy(selectedIds=state.selectedIds+id))
 }
 fun removeSeat(id: String) { val state=mutableState.value; publish(state.copy(selectedIds=state.selectedIds-id,focusedSeatId=state.focusedSeatId.takeUnless { it==id })) }
 fun clearSelection() { publish(mutableState.value.copy(selectedIds=emptySet(),focusedSeatId=null)) }
 fun setFilter(filter: SeatFilter) { publish(mutableState.value.copy(filter=filter)) }
 fun clearFilter() = setFilter(SeatFilter())
 fun focusSeat(id: String) {
  val state=mutableState.value
  if(id in state.selectedIds) publish(state.copy(focusedSeatId=id,focusRequest=state.focusRequest+1))
 }
 fun setSheetExpanded(expanded: Boolean) { publish(mutableState.value.copy(sheetExpanded=expanded)) }
}
