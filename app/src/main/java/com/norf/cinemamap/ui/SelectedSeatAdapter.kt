package com.norf.cinemamap.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.norf.cinemamap.R
import com.norf.cinemamap.databinding.ItemSelectedSeatBinding
import com.norf.cinemamap.model.Seat
import com.norf.cinemamap.model.SeatType

class SelectedSeatAdapter(private val onRemove: (String) -> Unit, private val onFocus: (String) -> Unit) :
 ListAdapter<Seat,SelectedSeatAdapter.Holder>(object: DiffUtil.ItemCallback<Seat>() {
  override fun areItemsTheSame(old: Seat,new: Seat)=old.id==new.id
  override fun areContentsTheSame(old: Seat,new: Seat)=old==new
 }) {
 private var focusedId: String? = null
 fun highlight(id: String?) {
  if (focusedId==id) return
  val old=currentList.indexOfFirst { it.id==focusedId }
  focusedId=id
  val next=currentList.indexOfFirst { it.id==id }
  if(old>=0) notifyItemChanged(old)
  if(next>=0) notifyItemChanged(next)
 }
 class Holder(val binding: ItemSelectedSeatBinding): RecyclerView.ViewHolder(binding.root)
 override fun onCreateViewHolder(parent: ViewGroup,viewType: Int) = Holder(ItemSelectedSeatBinding.inflate(LayoutInflater.from(parent.context),parent,false))
 override fun onBindViewHolder(holder: Holder,position: Int) {
  val seat=getItem(position); val b=holder.binding; val c=b.root.context
  val type=c.getString(when(seat.type) { SeatType.STANDARD -> R.string.standard_type; SeatType.VIP -> R.string.vip_type; SeatType.COUPLE -> R.string.couple_type })
  b.root.setBackgroundResource(if(seat.id==focusedId) R.drawable.selected_row_focused else R.drawable.selected_row)
  b.seatCode.text=seat.id
  b.seatType.text=c.getString(R.string.seat_type_focus,type)
  b.seatPrice.text=formatVnd(seat.priceVnd.toLong())
  b.seatDetails.setOnClickListener { onFocus(seat.id) }
  b.removeSeat.contentDescription=c.getString(R.string.remove_seat,seat.id)
  b.removeSeat.setOnClickListener { onRemove(seat.id) }
 }
}
