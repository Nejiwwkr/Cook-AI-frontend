package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.os.Bundle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.heytap.databaseengine.HeytapHealthApi
import com.nejiwwkr.chatwithdeepseek.fork.BaseActivity
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityFrontBinding
import com.nejiwwkr.chatwithdeepseek.fork.utils.isHeyTapHealthInstalled

class FrontActivity : BaseActivity() {

    private lateinit var binding: ActivityFrontBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //全屏
//        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityFrontBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView

        // 获取 NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_activity_front) as NavHostFragment
        val navController = navHostFragment.navController

        // 创建 AppBarConfiguration
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home,
                R.id.navigation_recipe,
                R.id.navigation_dashboard,
                R.id.navigation_notifications
            )
        )

        setSupportActionBar(binding.toolbar)

        // 然后设置ActionBar与导航控制器
        setupActionBarWithNavController(navController, appBarConfiguration)

        // 设置底部导航
        navView.setupWithNavController(navController)

        if (isHeyTapHealthInstalled()) {
            HeytapHealthApi.init(this)
        }
    }

    override fun onResume() {
        super.onResume()

        if (isHeyTapHealthInstalled()) {
            HeytapHealthApi.init(this)
        }
    }
}