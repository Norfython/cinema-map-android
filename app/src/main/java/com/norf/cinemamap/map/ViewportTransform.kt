package com.norf.cinemamap.map

import com.norf.cinemamap.model.WorldRect
import kotlin.math.min

data class WorldPoint(val x: Float, val y: Float)
data class ViewportState(val scale: Float, val offsetX: Float, val offsetY: Float)

/** All values use local View pixels and independent world units. */
class ViewportTransform(private val world: WorldRect) {
 var viewport = WorldRect(0f,0f,1f,1f)
  private set
 var state = ViewportState(1f,0f,0f)
  private set
 val minScale get() = min(viewport.width/world.width,viewport.height/world.height).coerceAtLeast(0.0001f)
 val maxScale get() = minScale*5f
 fun setViewport(usable: WorldRect, resetToFit: Boolean = true) {
  require(usable.width>0 && usable.height>0)
  viewport=usable
  setState(if(resetToFit) fitState() else state)
 }
 fun fitState(): ViewportState {
  val s=minScale
  return ViewportState(s,viewport.centerX-world.centerX*s,viewport.centerY-world.centerY*s)
 }
 fun setState(value: ViewportState) {
  val s=value.scale.coerceIn(minScale,maxScale)
  fun clamp(offset: Float,start: Float,end: Float,ws: Float,we: Float): Float =
   if((we-ws)*s<=end-start) (start+end-(ws+we)*s)/2 else offset.coerceIn(end-we*s,start-ws*s)
  state=ViewportState(s,clamp(value.offsetX,viewport.left,viewport.right,world.left,world.right),clamp(value.offsetY,viewport.top,viewport.bottom,world.top,world.bottom))
 }
 fun panBy(dx: Float,dy: Float) = setState(state.copy(offsetX=state.offsetX+dx,offsetY=state.offsetY+dy))
 fun worldToScreen(x: Float,y: Float) = WorldPoint(x*state.scale+state.offsetX,y*state.scale+state.offsetY)
 fun screenToWorld(x: Float,y: Float) = WorldPoint((x-state.offsetX)/state.scale,(y-state.offsetY)/state.scale)
 fun zoomTo(newScale: Float,focusX: Float,focusY: Float,previousFocusX: Float = focusX,previousFocusY: Float = focusY) {
  val anchor=screenToWorld(previousFocusX,previousFocusY)
  val s=newScale.coerceIn(minScale,maxScale)
  setState(ViewportState(s,focusX-anchor.x*s,focusY-anchor.y*s))
 }
 fun revealState(bounds: WorldRect): ViewportState {
  val previous=state
  setState(ViewportState(state.scale,viewport.centerX-bounds.centerX*state.scale,viewport.centerY-bounds.centerY*state.scale))
  val target=state
  state=previous
  return target
 }
}
