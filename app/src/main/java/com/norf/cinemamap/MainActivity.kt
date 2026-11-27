package com.norf.cinemamap

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.norf.cinemamap.model.SeatType
import com.norf.cinemamap.model.SeatFilter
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
 private var systemTop=0
 private var systemBottom=0
 private var systemLeft=0
 private var systemRight=0
 private var compactPortrait=false
 private var portraitModeSignature=""
 private var expandedHeight=0
 private var sheetDragged=false
 private var lastLayoutSignature=""
 private var lastFocusRequest=0L
 private var pendingListState: android.os.Parcelable? = null
 private var availabilityFeedback: Snackbar? = null
 private var legendDialog: androidx.appcompat.app.AlertDialog? = null
 // Match the inflated view tree, including while a rotation is recreating this Activity.
 private var landscape=false
 private fun dp(value: Int)=(value*resources.displayMetrics.density).toInt()
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  enableEdgeToEdge()
  pendingListState=savedInstanceState?.getParcelable("selectionListState")
  binding=ActivityMainBinding.inflate(layoutInflater)
  setContentView(binding.root)
  landscape=findViewById<View>(R.id.landscapeHeader)!=null
  sheet=ViewSelectionSheetBinding.bind(findViewById(R.id.selectionSheet))
  model=ViewModelProvider(this)[CinemaViewModel::class.java]
  ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view,insets ->
   val bars=insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
   systemLeft=bars.left; systemTop=bars.top; systemRight=bars.right; systemBottom=bars.bottom
   view.post { configureSheet() }
   insets
  }
  for ((id,color) in listOf(R.id.legendAvailable to 0xFFB7A399.toInt(),R.id.legendSelected to 0xFFBD353C.toInt(),R.id.legendBooked to 0xFFD6C7BD.toInt(),R.id.legendLocked to getColor(R.color.ink))) {
   findViewById<android.widget.TextView>(id)?.let { label ->
    val text=android.text.SpannableString(label.text)
    text.setSpan(android.text.style.ForegroundColorSpan(color),0,1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    label.text=text
   }
  }
  sheet.root.background=TicketDrawable(resources.displayMetrics.density,landscape)
  behavior=BottomSheetBehavior.from(sheet.root)
  behavior.isHideable=false; behavior.isFitToContents=true; behavior.skipCollapsed=false
  val adapter=SelectedSeatAdapter(model::removeSeat,model::focusSeat)
  sheet.selectedSeats.layoutManager=LinearLayoutManager(this)
  adapter.stateRestorationPolicy=RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
  sheet.selectedSeats.adapter=adapter
  sheet.selectedSeats.itemAnimator=null
  sheet.selectedSeats.isSaveEnabled=false
  val toggle=View.OnClickListener {
   val expanded=!model.uiState.value.sheetExpanded
   model.setSheetExpanded(expanded)
   behavior.state=if(expanded) BottomSheetBehavior.STATE_EXPANDED else BottomSheetBehavior.STATE_COLLAPSED
  }
  sheet.sheetToggle.setOnClickListener(toggle)
  sheet.sheetHandle.setOnClickListener(toggle)
  sheet.clearSelection.setOnClickListener { model.clearSelection() }
  binding.resetView.setOnClickListener { binding.cinemaMap.resetView(true) }
  setupFilters()
  binding.legendButton.setOnClickListener {
   legendDialog=MaterialAlertDialogBuilder(this).setBackground(androidx.appcompat.content.res.AppCompatResources.getDrawable(this,R.drawable.legend_background)).setTitle(R.string.legend_title).setMessage(R.string.legend_content)
    .setPositiveButton(R.string.close_legend,null).create().also { dialog -> dialog.setCanceledOnTouchOutside(true); dialog.show() }
  }
  binding.cinemaMap.onSeatTap=model::toggleSeat
  binding.cinemaMap.onUnavailableSeatTap={ _,status ->
   availabilityFeedback?.dismiss()
   availabilityFeedback=Snackbar.make(binding.root,if(status==SeatStatus.BOOKED) R.string.seat_booked else R.string.seat_locked,2200)
    .setAnchorView(sheet.root).also { it.show() }
  }
  behavior.addBottomSheetCallback(object: BottomSheetBehavior.BottomSheetCallback() {
   override fun onSlide(bottomSheet: View,slideOffset: Float) { updateVisibleArea() }
   override fun onStateChanged(bottomSheet: View,newState: Int) {
    if(newState==BottomSheetBehavior.STATE_DRAGGING) sheetDragged=true
    if(newState==BottomSheetBehavior.STATE_EXPANDED || newState==BottomSheetBehavior.STATE_COLLAPSED) {
     if(sheetDragged) { sheetDragged=false; model.setSheetExpanded(newState==BottomSheetBehavior.STATE_EXPANDED) }
     else if((newState==BottomSheetBehavior.STATE_EXPANDED)!=model.uiState.value.sheetExpanded) sheet.root.post {
      behavior.state=if(model.uiState.value.sheetExpanded) BottomSheetBehavior.STATE_EXPANDED else BottomSheetBehavior.STATE_COLLAPSED
     }
    }
    updateVisibleArea()
   }
  })
  binding.root.addOnLayoutChangeListener { _,_,_,_,_,_,_,_,_ -> configureSheet() }
  binding.root.viewTreeObserver.addOnGlobalLayoutListener { configureSheet(); updateVisibleArea() }
  binding.root.doOnLayout { configureSheet() }
  val back=onBackPressedDispatcher.addCallback(this,false) { model.setSheetExpanded(false); behavior.state=BottomSheetBehavior.STATE_COLLAPSED }
  lifecycleScope.launch {
   repeatOnLifecycle(Lifecycle.State.STARTED) {
    model.uiState.collect { state ->
     binding.cinemaMap.render(state.seats,state.selectedIds,state.filter,state.focusedSeatId)
     renderFilters(state)
     adapter.submitList(state.selectedSeats) { updateVisibleArea() }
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
     sheet.sheetToggle.setCompoundDrawablesRelativeWithIntrinsicBounds(0,0,if(state.sheetExpanded) R.drawable.ic_chevron_down else R.drawable.ic_chevron_up,0)
     back.isEnabled=state.sheetExpanded
     if(state.focusRequest!=lastFocusRequest) {
      lastFocusRequest=state.focusRequest
      state.focusedSeatId?.let { id -> binding.cinemaMap.post { updateVisibleArea(); binding.cinemaMap.focusSeat(id,true) } }
     }
    }
   }
  }
 }
 override fun onSaveInstanceState(outState: Bundle) {
  outState.putParcelable("selectionListState",pendingListState ?: sheet.selectedSeats.layoutManager?.onSaveInstanceState())
  super.onSaveInstanceState(outState)
 }
 override fun onDestroy() {
  legendDialog?.dismiss()
  availabilityFeedback?.dismiss()
  super.onDestroy()
 }
 private fun setupFilters() {
  val choices=listOf(binding.filterAll to null,binding.filterStandard to SeatType.STANDARD,binding.filterVip to SeatType.VIP,binding.filterCouple to SeatType.COUPLE)
  choices.forEach { (view,type) -> view.setOnClickListener { model.setFilter(model.uiState.value.filter.copy(type=type)) } }
  binding.filterStatus.setOnClickListener { anchor ->
   val statuses=listOf(null,com.norf.cinemamap.model.SeatStatus.AVAILABLE,com.norf.cinemamap.model.SeatStatus.BOOKED,com.norf.cinemamap.model.SeatStatus.LOCKED)
   PopupMenu(this,anchor,android.view.Gravity.END).apply {
    statuses.forEachIndexed { index,status -> menu.add(0,index+1,index,statusLabel(status)).apply { isCheckable=true; isChecked=status==model.uiState.value.filter.status } }
    setOnMenuItemClickListener { item -> model.setFilter(model.uiState.value.filter.copy(status=statuses[item.itemId-1])); true }
    show()
   }
  }
  binding.clearFilter.setOnClickListener { model.clearFilter() }
 }
 private fun typeLabel(type: SeatType?) = getString(when(type) {
  null -> R.string.all_filter; SeatType.STANDARD -> R.string.standard_type; SeatType.VIP -> R.string.vip_type; SeatType.COUPLE -> R.string.couple_type
 })
 private fun statusLabel(status: SeatStatus?) = getString(when(status) {
  null -> R.string.status_all_label; SeatStatus.AVAILABLE -> R.string.status_available_label; SeatStatus.BOOKED -> R.string.status_booked_label; SeatStatus.LOCKED -> R.string.status_locked_label
 })
 private fun renderFilters(state: CinemaUiState) {
  val choices=listOf(binding.filterAll to null,binding.filterStandard to SeatType.STANDARD,binding.filterVip to SeatType.VIP,binding.filterCouple to SeatType.COUPLE)
  choices.forEach { (view,type) ->
   val active=state.filter.type==type
   view.isSelected=active
   view.setBackgroundResource(if(active) R.drawable.chip_active_touch else R.drawable.chip_default_touch)
   view.setTextColor(if(active) android.graphics.Color.WHITE else getColor(R.color.ink))
  }
  binding.filterStatus.text=statusLabel(state.filter.status)
  val active=state.filter!=SeatFilter()
  binding.filterFeedback.visibility=if(active) View.VISIBLE else View.GONE
  val condition=getString(R.string.filter_condition,typeLabel(state.filter.type),statusLabel(state.filter.status))
  val count=state.matchingSeats.size
  val emptyPortrait=count==0 && !landscape && !compactPortrait
  binding.filterFeedback.orientation=if(emptyPortrait) android.widget.LinearLayout.VERTICAL else android.widget.LinearLayout.HORIZONTAL
  val messageParams=binding.filterMessage.layoutParams as android.widget.LinearLayout.LayoutParams
  val messageWidth=if(emptyPortrait) android.view.ViewGroup.LayoutParams.MATCH_PARENT else 0
  val messageWeight=if(emptyPortrait) 0f else 1f
  if(messageParams.width!=messageWidth || messageParams.weight!=messageWeight) {
   messageParams.width=messageWidth; messageParams.weight=messageWeight; binding.filterMessage.layoutParams=messageParams
  }
  binding.filterMessage.gravity=if(emptyPortrait) android.view.Gravity.CENTER else android.view.Gravity.START
  val clearWidth=if(emptyPortrait) android.view.ViewGroup.LayoutParams.MATCH_PARENT else dp(112)
  if(binding.clearFilter.layoutParams.width!=clearWidth) binding.clearFilter.layoutParams=binding.clearFilter.layoutParams.apply { width=clearWidth }
  val message=if(count==0) getString(R.string.filter_empty,condition) else getString(R.string.filter_results,count,condition)
  val fullMessage=message+if(state.outsideFilterCount>0) "\n"+getString(R.string.selection_outside_filter,state.outsideFilterCount) else ""
  binding.filterMessage.maxLines=if(compactPortrait) 2 else if(landscape) 1 else Int.MAX_VALUE
  binding.filterMessage.ellipsize=if(compactPortrait || landscape) android.text.TextUtils.TruncateAt.END else null
  binding.filterMessage.text=if(compactPortrait && count==0) {
   getString(R.string.filter_empty_compact)+if(state.outsideFilterCount>0) "\n"+getString(R.string.selection_outside_compact,state.outsideFilterCount) else ""
  } else if(landscape || compactPortrait) {
   if(state.outsideFilterCount>0) getString(R.string.filter_results_compact_outside,count,state.outsideFilterCount)
   else getString(R.string.filter_results_compact,count)
  } else fullMessage
  binding.filterMessage.contentDescription=fullMessage
  // Portrait has a separate count label; landscape keeps its compact map title.
  findViewById<android.widget.TextView>(R.id.mapCount)?.text=getString(R.string.map_result_count,count)
 }
 /** Preserve the map on short phones: reduce editorial chrome before reducing interaction. */
 private fun configurePortraitDensity(usableHeight: Int) {
  if(landscape) {
   val short=usableHeight/resources.displayMetrics.density<360
   val signature="landscape:$short"
   if(signature!=portraitModeSignature) {
    portraitModeSignature=signature
    findViewById<View>(R.id.landscapeHeader).layoutParams=findViewById<View>(R.id.landscapeHeader).layoutParams.apply { height=dp(if(short) 48 else 56) }
    findViewById<android.widget.TextView>(R.id.landscapeFilmTitle).textSize=if(short) 20f else 23f
   }
   return
  }
  val heightDp=usableHeight/resources.displayMetrics.density
  val compact=heightDp<760 || (resources.configuration.fontScale>1.15f && heightDp<880)
  val veryShort=heightDp<590
  val signature="$compact:$veryShort"
  if(signature==portraitModeSignature) return
  portraitModeSignature=signature
  compactPortrait=compact
  fun height(id: Int,value: Int) { findViewById<View>(id).layoutParams=findViewById<View>(id).layoutParams.apply { height=dp(value) } }
  findViewById<View>(R.id.brandHeader).visibility=if(compact && veryShort) View.GONE else View.VISIBLE
  height(R.id.brandHeader,if(compact) 40 else 48)
  findViewById<View>(R.id.filmPoster).layoutParams=findViewById<View>(R.id.filmPoster).layoutParams.apply {
   width=dp(if(compact) 36 else 54); height=dp(if(compact) 48 else 80)
  }
  findViewById<View>(R.id.filmEyebrow).visibility=if(compact) View.GONE else View.VISIBLE
  findViewById<android.widget.TextView>(R.id.filmTitle).apply {
   textSize=if(compact) { if(veryShort) 18f else 20f } else 26f
   maxLines=if(compact && veryShort) 1 else 2
   ellipsize=android.text.TextUtils.TruncateAt.END
  }
  findViewById<android.widget.TextView>(R.id.filmShowtime).textSize=if(compact) 10f else 12f
  findViewById<View>(R.id.gestureHint).visibility=if(compact) View.GONE else View.VISIBLE
  findViewById<View>(R.id.seatLegend).visibility=if(compact) View.GONE else View.VISIBLE
  findViewById<android.widget.LinearLayout>(R.id.mapControls).orientation=if(compact) android.widget.LinearLayout.HORIZONTAL else android.widget.LinearLayout.VERTICAL
  for(id in listOf(R.id.legendRow,R.id.resetView)) {
   findViewById<View>(id).layoutParams=android.widget.LinearLayout.LayoutParams(if(compact) 0 else android.view.ViewGroup.LayoutParams.MATCH_PARENT,if(id==R.id.resetView) dp(48) else android.view.ViewGroup.LayoutParams.WRAP_CONTENT,if(compact) 1f else 0f)
  }
  findViewById<View>(R.id.legendRow).minimumHeight=dp(if(compact) 48 else 56)
  binding.resetView.textSize=if(compact) 12f else 14f
  sheet.selectionSummary.maxLines=if(compact) 1 else 2
  sheet.selectionSummary.textSize=if(compact) 20f else 26f
  sheet.totalPrice.textSize=if(compact) 24f else 30f
  sheet.selectionCount.textSize=if(compact) 11f else 12f
  (sheet.totalPrice.parent as View).layoutParams=(sheet.totalPrice.parent as View).layoutParams.apply { height=dp(if(compact) 60 else 72) }
  renderFilters(model.uiState.value)
 }
 private fun configureSheet() {
  if(isDestroyed || isFinishing) return
  val height=binding.root.height-systemTop-systemBottom
  if(height<=0) return
  configurePortraitDensity(height)
  val rootPosition=IntArray(2); val mapPosition=IntArray(2)
  binding.root.getLocationInWindow(rootPosition); binding.cinemaMap.getLocationInWindow(mapPosition)
  val mapTop=(mapPosition[1]-rootPosition[1]).coerceAtLeast(0)
  val signature="$height:$mapTop:$systemTop:$systemBottom:$systemLeft:$systemRight"
  if(signature==lastLayoutSignature) return
  lastLayoutSignature=signature
  val landscapePeek=48+(48*resources.configuration.fontScale).toInt()
  val portraitPeek=if(compactPortrait) 108+(26*resources.configuration.fontScale).toInt() else 190
  val peek=min(dp(if(landscape) landscapePeek else portraitPeek),height/3)
  val target=max((height*if(landscape) 0.44f else 0.42f).toInt(),peek+dp(if(landscape) 48 else 110))
  val maximum=(binding.root.height-systemBottom-mapTop-dp(48)).coerceAtLeast(peek)
  expandedHeight=min(target,maximum)
  sheet.root.layoutParams=sheet.root.layoutParams.apply {
   this.height=expandedHeight+systemBottom
   (this as android.view.ViewGroup.MarginLayoutParams).apply { leftMargin=systemLeft; rightMargin=systemRight }
  }
  // Coordinator stays unpadded: behavior offsets and viewport share one coordinate space.
  behavior.peekHeight=peek+systemBottom
  binding.screenContent.setPadding(systemLeft,systemTop,systemRight,peek+systemBottom)
  behavior.state=if(model.uiState.value.sheetExpanded) BottomSheetBehavior.STATE_EXPANDED else BottomSheetBehavior.STATE_COLLAPSED
  sheet.root.post { updateVisibleArea() }
 }
 private fun updateVisibleArea() {
  if(expandedHeight==0) return
  val rootLocation=IntArray(2); val sheetLocation=IntArray(2); val mapLocation=IntArray(2)
  binding.root.getLocationInWindow(rootLocation); sheet.root.getLocationInWindow(sheetLocation); binding.cinemaMap.getLocationInWindow(mapLocation)
  val visible=(rootLocation[1]+binding.root.height-systemBottom-sheetLocation[1]).coerceIn(1,expandedHeight)
  (sheet.root.background as? TicketDrawable)?.setVisibleHeight(visible)
  if(sheet.sheetContent.layoutParams.height!=visible) sheet.sheetContent.layoutParams=sheet.sheetContent.layoutParams.apply { height=visible }
  binding.cinemaMap.setObscuredBottom((mapLocation[1]+binding.cinemaMap.height-sheetLocation[1]).coerceAtLeast(0))
  val stable=behavior.state==BottomSheetBehavior.STATE_EXPANDED || behavior.state==BottomSheetBehavior.STATE_COLLAPSED
  if(stable && (behavior.state==BottomSheetBehavior.STATE_EXPANDED)==model.uiState.value.sheetExpanded && sheet.selectedSeats.visibility==View.VISIBLE && (sheet.selectedSeats.adapter?.itemCount ?: 0)>0) {
   pendingListState?.let { saved -> pendingListState=null; sheet.selectedSeats.layoutManager?.onRestoreInstanceState(saved) }
  }
 }
}
