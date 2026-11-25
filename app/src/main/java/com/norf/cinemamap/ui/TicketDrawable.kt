package com.norf.cinemamap.ui
import android.graphics.*
import android.graphics.drawable.Drawable
/** Scalable ticket silhouette; dimensions are density-independent. */
class TicketDrawable(private val density: Float, private val landscape: Boolean = false) : Drawable() {
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 private val outline=Path()
 private val rect=RectF()
 private var visibleHeight = 0
 private fun paperHeight() = if (visibleHeight > 0) minOf(visibleHeight,bounds.height()).toFloat() else bounds.height().toFloat()
 fun setVisibleHeight(height: Int) {
  if (visibleHeight == height) return
  visibleHeight=height
  onBoundsChange(bounds)
  invalidateSelf()
 }
 override fun onBoundsChange(bounds: Rect) {
  val w=bounds.width().toFloat(); val h=paperHeight(); val d=density
  rect.set(0f,0f,w,if (landscape) h else h+20*d)
  outline.reset(); outline.fillType=Path.FillType.EVEN_ODD
  outline.addRoundRect(rect,20*d,20*d,Path.Direction.CW)
  val notchY = h * if (landscape) 0.5f else 0.64f
  outline.addCircle(0f,notchY,12*d,Path.Direction.CW)
  outline.addCircle(w,notchY,12*d,Path.Direction.CW)
 }
 override fun draw(canvas: Canvas) {
  val d=density; val w=bounds.width().toFloat(); val h=paperHeight()
  paint.color=0xFFFFFAF1.toInt(); paint.style=Paint.Style.FILL; canvas.drawPath(outline,paint)
  canvas.save(); canvas.clipPath(outline)
  paint.color=0xFFB48688.toInt(); canvas.drawRect(0f,0f,7*d,h,paint); canvas.drawRect(w-7*d,0f,w,h,paint)
  paint.color=0xFFFFFAF1.toInt()
  var y=12*d
  while(y<h) { canvas.drawRect(2*d,y,5*d,y+5*d,paint); canvas.drawRect(w-5*d,y,w-2*d,y+5*d,paint); y+=12*d }
  paint.color=0xFFDED2C8.toInt()
  var x=18*d
  if (!landscape) while(x<w-18*d) { canvas.drawCircle(x,h*0.64f,0.7f*d,paint); x+=6*d }
  canvas.restore()
 }
 override fun setAlpha(alpha: Int) { paint.alpha=alpha; invalidateSelf() }
 override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter=colorFilter; invalidateSelf() }
 @Deprecated("Required by Drawable") override fun getOpacity() = PixelFormat.TRANSLUCENT
}
