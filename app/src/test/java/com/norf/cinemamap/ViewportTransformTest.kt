package com.norf.cinemamap
import com.norf.cinemamap.map.*
import com.norf.cinemamap.model.WorldRect
import org.junit.Assert.*
import org.junit.Test
class ViewportTransformTest {
 @Test fun roundTripAndClamp() {
  val t=ViewportTransform(WorldRect(0f,0f,808f,624f)); t.setViewport(WorldRect(10f,20f,410f,320f))
  t.setState(ViewportState(1f,-100f,-150f))
  val p=t.worldToScreen(321f,234f); val q=t.screenToWorld(p.x,p.y)
  assertEquals(321f,q.x,0.001f); assertEquals(234f,q.y,0.001f)
  t.panBy(10000f,10000f); assertEquals(10f,t.state.offsetX,0.001f)
  t.panBy(-20000f,-20000f); assertEquals(410f-808f,t.state.offsetX,0.001f)
 }
 @Test fun smallAxisCenters() {
  val t=ViewportTransform(WorldRect(0f,0f,100f,400f)); t.setViewport(WorldRect(0f,0f,300f,300f))
  t.panBy(999f,999f); assertEquals(112.5f,t.state.offsetX,0.001f)
 }
 @Test fun zoomKeepsAnchorAndLimitsScale() {
  val t=ViewportTransform(WorldRect(0f,0f,808f,624f)); t.setViewport(WorldRect(0f,0f,404f,312f))
  val p=t.screenToWorld(202f,156f); t.zoomTo(1f,202f,156f)
  assertEquals(p,t.screenToWorld(202f,156f))
  t.zoomTo(100f,202f,156f); assertEquals(2.5f,t.state.scale,0.001f)
  t.zoomTo(0f,202f,156f); assertEquals(t.fitState(),t.state)
 }
 @Test fun revealRespectsVisibleViewport() {
  val t=ViewportTransform(WorldRect(0f,0f,808f,624f)); t.setViewport(WorldRect(0f,0f,404f,200f)); t.zoomTo(1f,202f,100f)
  t.setState(t.revealState(WorldRect(700f,568f,772f,600f)))
  val p=t.worldToScreen(736f,584f); assertTrue(p.x in 0f..404f && p.y in 0f..200f)
  t.setViewport(WorldRect(0f,0f,200f,404f),false); assertTrue(t.state.scale>=t.fitState().scale)
 }
 @Test fun movingPinchCentroidKeepsWorldAnchor() {
  val t=ViewportTransform(MapGeometry.worldBounds); t.setViewport(WorldRect(0f,0f,404f,312f)); t.zoomTo(1f,202f,156f)
  val anchor=t.screenToWorld(202f,156f)
  t.zoomTo(1f,222f,166f,202f,156f)
  assertEquals(anchor,t.screenToWorld(222f,166f))
 }
}
