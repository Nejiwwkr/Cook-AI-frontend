package com.nejiwwkr.chatwithdeepseek.fork.ui.activity.front.notifications

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import coil.load
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_PROFILE_ENTRANCE
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_PROFILE_ENTRANCE_FALLBACK
import com.nejiwwkr.chatwithdeepseek.fork.BIO_DESCRIPTION
import com.nejiwwkr.chatwithdeepseek.fork.CookAIApplication
import com.nejiwwkr.chatwithdeepseek.fork.DISPLAY_ID
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.USER_NAME
import com.nejiwwkr.chatwithdeepseek.fork.databinding.FragmentNotificationsBinding
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.User
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.LoginActivity
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.ProfileActivity
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.SettingActivity
import com.nejiwwkr.chatwithdeepseek.fork.utils.ConfigManager

class NotificationsFragment : Fragment() {
    private var _binding: FragmentNotificationsBinding? = null

    private var currentUser: User? = null

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)

        binding.settingsItem.setOnClickListener {
            startActivity(Intent(context, SettingActivity::class.java))
        }

        currentUser = CookAIApplication.accountRepository.getCurrentUser()

        binding.userInfoCard.setOnClickListener {
            if (currentUser != null) {
                startActivity(Intent(context, ProfileActivity::class.java))
            } else {
                startActivity(Intent(context, LoginActivity::class.java))
            }
        }

        CookAIApplication.accountRepository.currentUser.observe(viewLifecycleOwner, ::updateUserUI)

        val root: View = binding.root
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun updateUserUI(user: User?) {
        // 只有当数据真正变化时才更新 UI
        binding.tvUserId.text = context?.DISPLAY_ID?.format(user?.uid ?: "...")
        binding.tvUserName.text = user?.nickname ?: context?.USER_NAME
        binding.tvUserBio.text = user?.bio ?: context?.BIO_DESCRIPTION

        binding.userInfoCard.contentDescription = context?.ACCESSIBILITY_PROFILE_ENTRANCE?.format(
            binding.tvUserName.text,
            binding.tvUserBio.text
        ) ?: context?.ACCESSIBILITY_PROFILE_ENTRANCE_FALLBACK

        val avatarUrl = user?.avatar?.let {
            ConfigManager(requireContext()).getConfig().backend + it
        }
        binding.ivAvatar.load(avatarUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_default_avatar)
            error(R.drawable.ic_default_avatar)
        }
    }
}