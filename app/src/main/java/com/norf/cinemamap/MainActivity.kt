package com.norf.cinemamap

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.norf.cinemamap.databinding.ActivityMainBinding
import com.norf.cinemamap.databinding.ViewSelectionSheetBinding
import com.norf.cinemamap.model.SeatStatus
import com.norf.cinemamap.ui.*
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

class MainActivity : AppCompatActivity() {
 private lateinit var binding: ActivityMainBinding
 private lateinit var sheet: ViewSelectionSheetBinding
 private lateinit var behavior: BottomSheetBehavior<View>
 private lateinit var model: CinemaViewModel
 private var expandedHeight=0
 private var lastHeight=0
 private var lastFocusRequest=0L
 private val landscape get() = resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE
 private fun dp(value: Int)=(value*resources.displayMetrics.density).toInt()
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  enableEdgeToEdge()
  binding=ActivityMainBinding.inflate(layoutInflater)
  setContentView(binding.root)
  sheet=ViewSelectionSheetBinding.bind(findViewById(R.id.selectionSheet))
  model=ViewModelProvider(this)[CinemaViewModel::class.java]
  ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view,insets ->
   val bars=insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
   view.setPadding(bars.left,bars.top,bars.right,bars.bottom)
   insets
  }
  findViewById<android.widget.TextView>(R.id.seatLegend)?.let { legend ->
   val label=android.text.SpannableString(legend.text)
   for ((symbol,color) in listOf('\u25A0' to 0xFFBD353C.toInt(),'\u25B0' to 0xFFD6C7BD.toInt())) {
    val index=label.indexOf(symbol)
    if(index>=0) label.setSpan(android.text.style.ForegroundColorSpan(color),index,index+1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
   }
   legend.text=label
  }
  sheet.root.background=TicketDrawable(resources.displayMetrics.density,landscape)
  behavior=BottomSheetBehavior.from(sheet.root)
  behavior.isHideable=false; behavior.isFitToContents=true; behavior.skipCollapsed=false
  val adapter=SelectedSeatAdapter(model::removeSeat,model::focusSeat)
  sheet.selectedSeats.layoutManager=LinearLayoutManager(this)
  sheet.selectedSeats.adapter=adapter
  sheet.selectedSeats.itemAnimator=null
  val toggle=View.OnClickListener {
   behavior.state=if(behavior.state==BottomSheetBehavior.STATE_EXPANDED) BottomSheetBehavior.STATE_COLLAPSED else BottomSheetBehavior.STATE_EXPANDED
  }
  sheet.sheetToggle.setOnClickListener(toggle)
  sheet.sheetHandle.setOnClickListener(toggle)
  sheet.clearSelection.setOnClickListener { model.clearSelection() }
  binding.resetView.setOnClickListener { binding.cinemaMap.resetView(true) }
  binding.cinemaMap.onSeatTap=model::toggleSeat
  binding.cinemaMap.onUnavailableSeatTap={ _,status ->
   Toast.makeText(this,if(status==SeatStatus.BOOKED) R.string.seat_booked else R.string.seat_locked,Toast.LENGTH_SHORT).show()
  }
  behavior.addBottomSheetCallback(object: BottomSheetBehavior.BottomSheetCallback() {
   override fun onSlide(bottomSheet: View,slideOffset: Float) { updateVisibleArea() }
   override fun onStateChanged(bottomSheet: View,newState: Int) {
    if(newState==BottomSheetBehavior.STATE_EXPANDED || newState==BottomSheetBehavior.STATE_COLLAPSED)
     model.setSheetExpanded(newState==BottomSheetBehavior.STATE_EXPANDED)
    updateVisibleArea()
   }
  })
  binding.root.addOnLayoutChangeListener { _,_,_,_,_,_,_,_,_ -> configureSheet() }
  binding.root.viewTreeObserver.addOnGlobalLayoutListener { updateVisibleArea() }
  binding.root.doOnLayout { configureSheet() }
  val back=onBackPressedDispatcher.addCallback(this,false) { behavior.state=BottomSheetBehavior.STATE_COLLAPSED }
  lifecycleScope.launch {
   repeatOnLifecycle(Lifecycle.State.STARTED) {
    model.uiState.collect { state ->
     binding.cinemaMap.render(state.seats,state.selectedIds,state.filter,state.focusedSeatId)
     adapter.submitList(state.selectedSeats)
     adapter.highlight(state.focusedSeatId)
     val hasSelection=state.selectedIds.isNotEmpty()
     sheet.selectionSummary.text=if(hasSelection) state.selectedSeats.joinToString(" \u00B7 ") { it.id } else getString(R.string.empty_selection)
     sheet.selectionSummary.setCompoundDrawablesRelativeWithIntrinsicBounds(if(hasSelection) R.drawable.ic_selected_seat_badge else 0,0,0,0)
     sheet.selectionSummary.compoundDrawablePadding=dp(12)
     sheet.selectionSummary.visibility=if(state.sheetExpanded && hasSelection) View.GONE else View.VISIBLE
     sheet.selectedSeats.visibility=if(state.sheetExpanded && hasSelection) View.VISIBLE else View.GONE
     sheet.selectionCount.text=if(hasSelection) getString(R.string.ticket_total_count,state.selectedIds.size,state.capacity) else getString(R.string.ticket_total_empty)
     sheet.totalPrice.text=formatVnd(state.totalVnd)
     sheet.clearSelection.visibility=if(hasSelection) View.VISIBLE else View.GONE
     sheet.sheetToggle.setText(if(state.sheetExpanded) R.string.collapse_sheet else R.string.details_placeholder)
     back.isEnabled=state.sheetExpanded
     if(state.focusRequest!=lastFocusRequest) {
      lastFocusRequest=state.focusRequest
      state.focusedSeatId?.let { id -> binding.cinemaMap.post { updateVisibleArea(); binding.cinemaMap.focusSeat(id,true) } }
     }
    }
   }
  }
 }
 private fun configureSheet() {
  val height=binding.root.height-binding.root.paddingTop-binding.root.paddingBottom
  if(height<=0 || height==lastHeight) return
  lastHeight=height
  val peek=min(dp(if(landscape) 84 else 190),height/3)
  expandedHeight=min(height,max((height*if(landscape) 0.44f else 0.42f).toInt(),peek+dp(if(landscape) 48 else 110)))
  sheet.root.layoutParams=sheet.root.layoutParams.apply { this.height=expandedHeight+binding.root.paddingBottom+binding.root.paddingTop }
  // BottomSheetBehavior offsets from the padded child origin.
  behavior.peekHeight=peek+binding.root.paddingBottom+binding.root.paddingTop
  binding.screenContent.setPadding(0,0,0,peek)
  behavior.state=if(model.uiState.value.sheetExpanded) BottomSheetBehavior.STATE_EXPANDED else BottomSheetBehavior.STATE_COLLAPSED
  sheet.root.post { updateVisibleArea() }
 }
 private fun updateVisibleArea() {
  if(expandedHeight==0) return
  val rootLocation=IntArray(2); val sheetLocation=IntArray(2); val mapLocation=IntArray(2)
  binding.root.getLocationInWindow(rootLocation); sheet.root.getLocationInWindow(sheetLocation); binding.cinemaMap.getLocationInWindow(mapLocation)
  val visible=(rootLocation[1]+binding.root.height-binding.root.paddingBottom-sheetLocation[1]).coerceIn(1,expandedHeight)
  (sheet.root.background as? TicketDrawable)?.setVisibleHeight(visible)
  if(sheet.sheetContent.layoutParams.height!=visible) sheet.sheetContent.layoutParams=sheet.sheetContent.layoutParams.apply { height=visible }
  binding.cinemaMap.setObscuredBottom((mapLocation[1]+binding.cinemaMap.height-sheetLocation[1]).coerceAtLeast(0))
 }
}
