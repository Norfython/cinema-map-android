package com.norf.cinemamap.model
data class WorldRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
 val width get() = right-left
 val height get() = bottom-top
 val centerX get() = (left+right)/2
 val centerY get() = (top+bottom)/2
}
