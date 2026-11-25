package com.norf.cinemamap.map

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.norf.cinemamap.R
import com.norf.cinemamap.model.*
import android.animation.ValueAnimator
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ViewConfiguration
import kotlin.math.hypot

/** One world transform for seats, screen, row labels and the central guide. */
class CinemaMapView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
 private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
 private val path = Path()
 private val spiderEyes = requireNotNull(androidx.appcompat.content.res.AppCompatResources.getDrawable(context,R.drawable.ic_spider_eyes))
 private val dash = DashPathEffect(floatArrayOf(7f,5f),0f)
 private val regular = ResourcesCompat.getFont(context,R.font.roboto)
 private val bold = Typeface.create(regular,Typeface.BOLD)
 private var seats: List<Seat> = emptyList()
 private var selected = emptySet<String>()
 private var filter = SeatFilter()
 private var focus: String? = null
 private var zone: WorldRect? = null
 private val transform = ViewportTransform(MapGeometry.worldBounds)
 private var hitTester = SeatHitTester(emptyList())
 private var animator: ValueAnimator? = null
 private var obscuredBottom = 0
 private var overview = true
 private var pointerId = -1
 private var downX = 0f
 private var downY = 0f
 private var lastX = 0f
 private var lastY = 0f
 private var dragged = false
 private var multiTouch = false
 private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
 private var previousFocusX = 0f
 private var previousFocusY = 0f
 private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
  override fun onScaleBegin(detector: ScaleGestureDetector): Boolean { multiTouch=true; previousFocusX=detector.focusX; previousFocusY=detector.focusY; return true }
  override fun onScale(detector: ScaleGestureDetector): Boolean {
   transform.zoomTo(transform.state.scale*detector.scaleFactor,detector.focusX,detector.focusY,previousFocusX,previousFocusY)
   previousFocusX=detector.focusX; previousFocusY=detector.focusY
   invalidate(); return true
  }
 })
 var onSeatTap: ((String) -> Unit)? = null
 var onUnavailableSeatTap: ((String, SeatStatus) -> Unit)? = null
 fun render(seats: List<Seat>, selectedIds: Set<String> = emptySet(), filter: SeatFilter = SeatFilter(), focusedSeatId: String? = null) {
  if (this.seats != seats) {
   this.seats=seats.toList()
   hitTester=SeatHitTester(this.seats)
   zone=if(seats.isEmpty()) null else MapGeometry.centralZoneBounds(seats)
  }
  selected=selectedIds.toSet(); this.filter=filter
  if(focusedSeatId==null) { focus=null; removeCallbacks(clearFocus) }
  invalidate()
 }
 override fun onSizeChanged(w: Int,h: Int,oldw: Int,oldh: Int) { updateViewport(overview) }
 private fun updateViewport(reset: Boolean) {
  val bottom=height-paddingBottom-obscuredBottom
  if(width>paddingLeft+paddingRight && bottom>paddingTop) {
   animator?.cancel()
   transform.setViewport(WorldRect(paddingLeft.toFloat(),paddingTop.toFloat(),(width-paddingRight).toFloat(),bottom.toFloat()),reset)
   invalidate()
  }
 }
 fun setObscuredBottom(pixels: Int) {
  val next=pixels.coerceIn(0,(height-paddingTop-paddingBottom-1).coerceAtLeast(0))
  if(next!=obscuredBottom) { obscuredBottom=next; updateViewport(overview) }
 }
 fun resetView(animated: Boolean = true) { overview=true; animateTo(transform.fitState(),animated) }
 private val clearFocus = Runnable { focus=null; invalidate() }
 fun focusSeat(id: String,animated: Boolean = true) {
  val seat=seats.firstOrNull { it.id==id } ?: return
  overview=false
  focus=id; removeCallbacks(clearFocus); postDelayed(clearFocus,1800)
  animateTo(transform.revealState(seat.bounds),animated)
 }
 private fun animateTo(target: ViewportState,animated: Boolean) {
  animator?.cancel()
  if(!animated) { transform.setState(target); invalidate(); return }
  val from=transform.state
  animator=ValueAnimator.ofFloat(0f,1f).apply {
   duration=280
   addUpdateListener { value ->
    val f=value.animatedValue as Float
    transform.setState(ViewportState(from.scale+(target.scale-from.scale)*f,from.offsetX+(target.offsetX-from.offsetX)*f,from.offsetY+(target.offsetY-from.offsetY)*f))
    invalidate()
   }
   start()
  }
 }
 override fun onTouchEvent(event: MotionEvent): Boolean {
  if(event.actionMasked==MotionEvent.ACTION_DOWN) {
   overview=false
   animator?.cancel(); pointerId=event.getPointerId(0)
   downX=event.x; downY=event.y; lastX=event.x; lastY=event.y
   dragged=false; multiTouch=false
   parent?.requestDisallowInterceptTouchEvent(true)
  }
  scaleDetector.onTouchEvent(event)
  when(event.actionMasked) {
   MotionEvent.ACTION_POINTER_DOWN -> multiTouch=true
   MotionEvent.ACTION_MOVE -> {
    val index=event.findPointerIndex(pointerId)
    if(index>=0) {
     val x=event.getX(index); val y=event.getY(index)
     if(!dragged && hypot(x-downX,y-downY)>touchSlop) dragged=true
     if(dragged && !scaleDetector.isInProgress) transform.panBy(x-lastX,y-lastY)
     lastX=x; lastY=y; invalidate()
    }
   }
   MotionEvent.ACTION_POINTER_UP -> {
    if(event.getPointerId(event.actionIndex)==pointerId) {
     val index=if(event.actionIndex==0) 1 else 0
     pointerId=event.getPointerId(index); lastX=event.getX(index); lastY=event.getY(index)
    }
   }
   MotionEvent.ACTION_UP -> {
    if(!dragged && !multiTouch) {
     performClick()
     val world=transform.screenToWorld(event.x,event.y)
     hitTester.hitTest(world.x,world.y)?.let { seat ->
      if(seat.baseStatus!=SeatStatus.AVAILABLE) onUnavailableSeatTap?.invoke(seat.id,seat.baseStatus)
      else if(seat.id in selected || filter.matches(seat)) onSeatTap?.invoke(seat.id)
     }
    }
    pointerId=-1; parent?.requestDisallowInterceptTouchEvent(false)
   }
   MotionEvent.ACTION_CANCEL -> { dragged=true; multiTouch=true; pointerId=-1; parent?.requestDisallowInterceptTouchEvent(false) }
  }
  return true
 }
 override fun performClick(): Boolean { super.performClick(); return true }
 override fun onDetachedFromWindow() { animator?.cancel(); removeCallbacks(clearFocus); super.onDetachedFromWindow() }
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
  canvas.save(); canvas.clipRect(paddingLeft,paddingTop,width-paddingRight,height-paddingBottom-obscuredBottom)
  val state=transform.state
  canvas.translate(state.offsetX,state.offsetY); canvas.scale(state.scale,state.scale)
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
  val border=if(chosen) fill else if(s.type==SeatType.VIP) WINE else OUTLINE
  round(c,2f,1f,w-2,29f,if(s.type==SeatType.VIP) 7f else 4f,fill)
  round(c,2f,1f,w-2,29f,if(s.type==SeatType.VIP) 7f else 4f,border,true)
  round(c,1f,25f,w-1,31f,3f,fill)
  round(c,1f,25f,w-1,31f,3f,border,true)
  if(s.type==SeatType.VIP) {
   round(c,0.5f,18.5f,3.5f,29f,1f,border); round(c,28.5f,18.5f,31.5f,29f,1f,border)
   path.reset(); path.moveTo(11f,1.08333f); path.lineTo(13.5f,3.16667f); path.lineTo(16f,0.25f); path.lineTo(18.5f,3.16667f); path.lineTo(21f,1.08333f); path.lineTo(20.16667f,4.83333f); path.lineTo(11.83333f,4.83333f); path.close()
   paint.style=Paint.Style.FILL; paint.color=if(chosen) Color.WHITE else WINE; c.drawPath(path,paint)
   c.drawRect(12f,5.2f,20f,5.8f,paint)
  }
  if(s.type==SeatType.COUPLE) { paint.color=OUTLINE; paint.strokeWidth=1.2f; c.drawLine(36f,1f,36f,3.2f,paint) }
  if(chosen) {
   val eyeScale=if(s.type==SeatType.VIP) 0.5f else 1f
   c.save()
   c.translate(w/2-14f*eyeScale,if(s.type==SeatType.VIP) 6.25f else 0f)
   c.scale(eyeScale,eyeScale)
   spiderEyes.setBounds(0,0,28,22)
   spiderEyes.draw(c)
   c.restore()
  }
  val label=when { chosen -> s.number.toString(); s.baseStatus==SeatStatus.BOOKED -> "\u2013"; s.baseStatus==SeatStatus.LOCKED -> "\u00D7"; else -> s.number.toString() }
  text(c,label,w/2,if(chosen) 30f else if(s.type==SeatType.VIP) 22f else 21f,if(chosen) { if(s.type==SeatType.VIP) 13f else 10.667f } else if(s.type==SeatType.VIP) 14f else 13f,ink,s.type==SeatType.VIP)
  if(s.id==focus) round(c,-2.5f,-2.5f,w+2.5f,34.5f,6f,ACCENT,true)
 }
 companion object {
  private val INK=0xFF51464C.toInt(); private val WINE=0xFF742934.toInt()
  private val ACCENT=0xFFB63A42.toInt(); private val OUTLINE=0xFFB7A399.toInt()
 }
}
