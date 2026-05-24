package com.nejiwwkr.chatwithdeepseek.fork.ui.view

import android.content.Context
import android.util.AttributeSet
import android.view.View

class SquareView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        // 获取测量后的宽度和高度
        val width = measuredWidth
        val height = measuredHeight

        // 取较小值作为正方形的边长
        val size = if (width < height) width else height

        // 重新设置测量结果，强制宽高相等
        setMeasuredDimension(size, size)
    }
}