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
 class Holder(val binding: ItemSelectedSeatBinding): RecyclerView.ViewHolder(binding.root)
 override fun onCreateViewHolder(parent: ViewGroup,viewType: Int) = Holder(ItemSelectedSeatBinding.inflate(LayoutInflater.from(parent.context),parent,false))
 override fun onBindViewHolder(holder: Holder,position: Int) {
  val seat=getItem(position); val b=holder.binding; val c=b.root.context
  val type=c.getString(when(seat.type) { SeatType.STANDARD -> R.string.standard_type; SeatType.VIP -> R.string.vip_type; SeatType.COUPLE -> R.string.couple_type })
  b.seatDetails.text=c.getString(R.string.seat_row,seat.id,type,formatVnd(seat.priceVnd.toLong()))
  b.seatDetails.setOnClickListener { onFocus(seat.id) }
  b.removeSeat.contentDescription=c.getString(R.string.remove_seat,seat.id)
  b.removeSeat.setOnClickListener { onRemove(seat.id) }
 }
}
