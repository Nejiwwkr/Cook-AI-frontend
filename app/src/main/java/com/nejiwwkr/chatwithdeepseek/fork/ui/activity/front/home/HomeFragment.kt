package com.nejiwwkr.chatwithdeepseek.fork.ui.activity.front.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.nejiwwkr.chatwithdeepseek.fork.databinding.FragmentHomeBinding
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.MainActivity
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.PhotoActivity
import com.nejiwwkr.chatwithdeepseek.fork.ui.adapter.HomeCardAdapter
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var cardAdapter: HomeCardAdapter

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        binding.recommendRecyclerView.apply {
            layoutManager = LinearLayoutManager(
                context,
                LinearLayoutManager.HORIZONTAL, false
            )
            adapter = RecommendAdapter(context)
        }
        val homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        lifecycleScope.launch {
            homeViewModel.recommend.collect {value ->
                (binding.recommendRecyclerView.adapter as RecommendAdapter).submitList(value)
            }
        }

        binding.gotoChat.setOnClickListener {
            startActivity(Intent(context, MainActivity::class.java))
        }

        binding.gotoPhoto.setOnClickListener {
            startActivity(Intent(context, PhotoActivity::class.java))
        }


        viewPager = binding.viewPager
        tabLayout = binding.tabLayout

        // 设置预加载（优化滑动体验）
        viewPager.offscreenPageLimit = 3 // 预加载左右各2张

        // 设置 Adapter
        cardAdapter = HomeCardAdapter(homeViewModel.cardList.value)
        viewPager.adapter = cardAdapter

        // 关联指示器
        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}