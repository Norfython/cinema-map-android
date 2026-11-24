package com.norf.cinemamap.map

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.norf.cinemamap.R
import com.norf.cinemamap.model.*
import kotlin.math.min

/** One world transform for seats, screen, row labels and the central guide. */
class CinemaMapView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
 private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
 private val path = Path()
 private val dash = DashPathEffect(floatArrayOf(7f,5f),0f)
 private val regular = ResourcesCompat.getFont(context,R.font.roboto)
 private val bold = Typeface.create(regular,Typeface.BOLD)
 private var seats: List<Seat> = emptyList()
 private var selected = emptySet<String>()
 private var filter = SeatFilter()
 private var focus: String? = null
 private var zone: WorldRect? = null
 private var scale = 1f
 private var dx = 0f
 private var dy = 0f
 var onSeatTap: ((String) -> Unit)? = null
 var onUnavailableSeatTap: ((String, SeatStatus) -> Unit)? = null
 fun render(seats: List<Seat>, selectedIds: Set<String> = emptySet(), filter: SeatFilter = SeatFilter(), focusedSeatId: String? = null) {
  this.seats=seats.toList(); selected=selectedIds.toSet(); this.filter=filter; focus=focusedSeatId
  zone=if(seats.isEmpty()) null else MapGeometry.centralZoneBounds(seats)
  invalidate()
 }
 override fun onSizeChanged(w: Int,h: Int,oldw: Int,oldh: Int) {
  scale=min((w-paddingLeft-paddingRight)/808f,(h-paddingTop-paddingBottom)/624f).coerceAtLeast(0.001f)
  dx=paddingLeft+(w-paddingLeft-paddingRight-808f*scale)/2
  dy=paddingTop+(h-paddingTop-paddingBottom-624f*scale)/2
 }
 private fun text(c: Canvas, value: String,x: Float,y: Float,size: Float,color: Int=INK,heavy: Boolean=false) {
  paint.style=Paint.Style.FILL; paint.color=color; paint.textSize=size; paint.typeface=if(heavy) bold else regular
  paint.textAlign=Paint.Align.CENTER; c.drawText(value,x,y,paint)
 }
 private fun round(c: Canvas,l: Float,t: Float,r: Float,b: Float,radius: Float,color: Int,stroke: Boolean=false) {
  paint.color=color; paint.style=if(stroke) Paint.Style.STROKE else Paint.Style.FILL; paint.strokeWidth=1.4f
  c.drawRoundRect(l,t,r,b,radius,radius,paint)
 }
 override fun onDraw(canvas: Canvas) {
  super.onDraw(canvas)
  canvas.save(); canvas.clipRect(paddingLeft,paddingTop,width-paddingRight,height-paddingBottom)
  canvas.translate(dx,dy); canvas.scale(scale,scale)
  path.reset(); path.moveTo(92f,66f); path.cubicTo(104f,12f,140f,20f,184f,20f); path.lineTo(624f,20f); path.cubicTo(668f,20f,704f,12f,716f,66f)
  paint.color=ACCENT; paint.style=Paint.Style.STROKE; paint.strokeWidth=2f; canvas.drawPath(path,paint)
  text(canvas,context.getString(R.string.screen_label),404f,91f,18f)
  text(canvas,context.getString(R.string.standard_label),63f,105f,15f,INK,true)
  text(canvas,"VIP",42f,289f,15f,INK,true)
  text(canvas,context.getString(R.string.couple_label),65f,517f,15f,INK,true)
  for(seat in seats) {
   if(seat.number==1) text(canvas,seat.row.toString(),5f,seat.bounds.centerY+5,16f)
   canvas.save(); canvas.translate(seat.bounds.left,seat.bounds.top)
   val dimmed = !filter.matches(seat) && seat.id !in selected
   if(dimmed) canvas.saveLayerAlpha(-4f,-4f,seat.bounds.width+4f,36f,70)
   drawSeat(canvas,seat)
   if(dimmed) canvas.restore()
   canvas.restore()
  }
  zone?.let { b ->
   paint.pathEffect=dash
   round(canvas,b.left-7,b.top-3,b.right+7,b.bottom+3,7f,ACCENT,true)
   paint.pathEffect=null
   text(canvas,context.getString(R.string.central_label),b.centerX,b.top-10,15f,ACCENT)
  }
  canvas.restore()
 }
 private fun drawSeat(c: Canvas,s: Seat) {
  val w=s.bounds.width
  val chosen=s.id in selected
  val fill=when { chosen -> 0xFFBD353C.toInt(); s.baseStatus==SeatStatus.BOOKED -> 0xFFD6C7BD.toInt(); s.baseStatus==SeatStatus.LOCKED -> 0xFFEEE8E1.toInt(); else -> 0xFFFFFAF4.toInt() }
  val ink=if(chosen) Color.WHITE else INK
  round(c,2f,1f,w-2,29f,if(s.type==SeatType.VIP) 7f else 4f,fill)
  round(c,2f,1f,w-2,29f,if(s.type==SeatType.VIP) 7f else 4f,OUTLINE,true)
  round(c,1f,25f,w-1,31f,3f,fill)
  round(c,1f,25f,w-1,31f,3f,OUTLINE,true)
  if(s.type==SeatType.VIP) {
   round(c,0.5f,18.5f,3.5f,29f,1f,OUTLINE); round(c,28.5f,18.5f,31.5f,29f,1f,OUTLINE)
   path.reset(); path.moveTo(10f,7f); path.lineTo(9f,3f); path.lineTo(13f,5f); path.lineTo(16f,1f); path.lineTo(19f,5f); path.lineTo(23f,3f); path.lineTo(22f,7f); path.close()
   paint.style=Paint.Style.FILL; paint.color=if(chosen) Color.WHITE else WINE; c.drawPath(path,paint)
  }
  if(s.type==SeatType.COUPLE) { paint.color=OUTLINE; paint.strokeWidth=1.2f; c.drawLine(36f,1f,36f,3.2f,paint) }
  if(chosen) {
   paint.color=Color.WHITE; paint.style=Paint.Style.FILL
   path.reset(); path.moveTo(w/2-10,9f); path.lineTo(w/2-2,13f); path.quadTo(w/2-8,17f,w/2-10,9f)
   path.moveTo(w/2+10,9f); path.lineTo(w/2+2,13f); path.quadTo(w/2+8,17f,w/2+10,9f)
   c.drawPath(path,paint)
  }
  val label=when { chosen -> s.number.toString(); s.baseStatus==SeatStatus.BOOKED -> "\u2013"; s.baseStatus==SeatStatus.LOCKED -> "\u00D7"; else -> s.number.toString() }
  text(c,label,w/2,if(chosen) 26f else if(s.type==SeatType.VIP) 22f else 21f,if(chosen) 13f else if(s.type==SeatType.VIP) 14f else 13f,ink,s.type==SeatType.VIP)
  if(s.id==focus) round(c,-2.5f,-2.5f,w+2.5f,34.5f,6f,ACCENT,true)
 }
 companion object {
  private val INK=0xFF51464C.toInt(); private val WINE=0xFF742934.toInt()
  private val ACCENT=0xFFB63A42.toInt(); private val OUTLINE=0xFFB7A399.toInt()
 }
}
