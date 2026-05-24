package com.nejiwwkr.chatwithdeepseek.fork.ui.view

import android.content.Context
import android.util.AttributeSet
import android.widget.RadioGroup
import kotlin.math.max

class AutoWrapRadioGroup @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : RadioGroup(context, attrs) {

    private var lineHeight = 0

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)

        // 计算子View
        measureChildren(widthMeasureSpec, heightMeasureSpec)

        var maxWidth = 0
        var currentLineWidth = 0
        var totalHeight = paddingTop + paddingBottom
        lineHeight = 0

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == GONE) continue

            val params = child.layoutParams as MarginLayoutParams
            val childWidth = child.measuredWidth + params.leftMargin + params.rightMargin
            val childHeight = child.measuredHeight + params.topMargin + params.bottomMargin

            lineHeight = max(lineHeight, childHeight)

            if (currentLineWidth + childWidth > width - paddingLeft - paddingRight) {
                // 需要换行
                totalHeight += lineHeight
                currentLineWidth = childWidth
                maxWidth = max(maxWidth, currentLineWidth)
            } else {
                currentLineWidth += childWidth
                maxWidth = max(maxWidth, currentLineWidth)
            }
        }

        totalHeight += lineHeight // 加上最后一行的高度

        setMeasuredDimension(
            if (widthMode == MeasureSpec.EXACTLY) width else maxWidth + paddingLeft + paddingRight,
            totalHeight
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val width = r - l
        var curLeft = paddingLeft
        var curTop = paddingTop
        var maxLineHeight = 0

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == GONE) continue

            val params = child.layoutParams as MarginLayoutParams
            val childWidth = child.measuredWidth
            val childHeight = child.measuredHeight

            if (curLeft + childWidth + params.rightMargin > width - paddingRight) {
                // 换行
                curLeft = paddingLeft
                curTop += maxLineHeight
                maxLineHeight = 0
            }

            val childLeft = curLeft + params.leftMargin
            val childTop = curTop + params.topMargin

            child.layout(
                childLeft,
                childTop,
                childLeft + childWidth,
                childTop + childHeight
            )

            curLeft += childWidth + params.leftMargin + params.rightMargin
            maxLineHeight = max(maxLineHeight, childHeight + params.topMargin + params.bottomMargin)
        }
    }
}