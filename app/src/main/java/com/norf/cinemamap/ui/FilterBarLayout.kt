package com.norf.cinemamap.ui

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.TextView
import com.norf.cinemamap.R
import kotlin.math.ceil

/** Reflow depends on available width and font size, never on the current filter. */
class FilterBarLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : LinearLayout(context,attrs) {
 override fun onMeasure(widthMeasureSpec: Int,heightMeasureSpec: Int) {
  val types=getChildAt(0)
  val status=getChildAt(1) as TextView
  types.measure(MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED))
  val labels=listOf(R.string.status_all_label,R.string.status_available_label,R.string.status_booked_label,R.string.status_locked_label)
  val statusWidth=ceil(labels.maxOf { status.paint.measureText(context.getString(it)) }).toInt()+status.compoundPaddingLeft+status.compoundPaddingRight
  val available=MeasureSpec.getSize(widthMeasureSpec)-paddingLeft-paddingRight
  val stacked=MeasureSpec.getMode(widthMeasureSpec)!=MeasureSpec.UNSPECIFIED && types.measuredWidth+statusWidth>available
  orientation=if(stacked) VERTICAL else HORIZONTAL
  (status.layoutParams as LayoutParams).apply {
   width=if(stacked) LayoutParams.MATCH_PARENT else 0
   weight=if(stacked) 0f else 1f
  }
  super.onMeasure(widthMeasureSpec,heightMeasureSpec)
 }
}
