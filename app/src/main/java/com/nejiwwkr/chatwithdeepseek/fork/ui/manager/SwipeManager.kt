package com.nejiwwkr.chatwithdeepseek.fork.ui.manager

import android.view.MotionEvent
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.RecyclerView
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityMainBinding
import kotlin.math.abs

class SwipeManager(
    private val drawerLayout: DrawerLayout,
    private val binding: ActivityMainBinding,
)  {
    fun setup() {
        binding.chatRecyclerView.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
            private var initialX = 0f
            private var initialY = 0f
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = e.x
                        initialY = e.y
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val deltaX = e.x - initialX
                        val deltaY = e.y - initialY

                        // 检测向右滑动
                        if (deltaX > 100 && abs(deltaY) < abs(deltaX) * 0.5) { // 确保主要是水平滑动
                            if (!drawerLayout.isDrawerOpen(GravityCompat.START)) {
                                drawerLayout.openDrawer(GravityCompat.START)
                                return true // 拦截事件
                            }
                        }
                    }
                }
                return false
            }

            override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {}
            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {}
        })
    }
}