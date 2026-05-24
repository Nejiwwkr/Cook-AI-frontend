package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import coil.load
import com.nejiwwkr.chatwithdeepseek.fork.BaseActivity
import com.nejiwwkr.chatwithdeepseek.fork.CookAIApplication
import com.nejiwwkr.chatwithdeepseek.fork.ERROR_INTERNET
import com.nejiwwkr.chatwithdeepseek.fork.MODIFY_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.UPLOAD_AVATAR_ERROR
import com.nejiwwkr.chatwithdeepseek.fork.UPLOAD_AVATAR_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.data.repository.AccountRepository
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityProfileBinding
import com.nejiwwkr.chatwithdeepseek.fork.service.AvatarResponse
import com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel.ProfileViewModel
import com.nejiwwkr.chatwithdeepseek.fork.utils.ConfigManager
import com.nejiwwkr.chatwithdeepseek.fork.utils.ImagePickerHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

class ProfileActivity : BaseActivity() {
    private val profileScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by lazy { ProfileViewModel() }

    private lateinit var imagePickerHelper: ImagePickerHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        imagePickerHelper = ImagePickerHelper(this)

        initViews()
        observeUpdateResult()
    }

    private fun initViews() {
        binding.logoutContainer.setOnClickListener {
            CookAIApplication.accountRepository.logout()
            startActivity(Intent(this, FrontActivity::class.java))
            finish()
        }

        binding.backButton.setOnClickListener {
            finish()
        }

        val currentUser = CookAIApplication.accountRepository.getCurrentUser()

        binding.nicknameEditText.setText(currentUser?.nickname)
        binding.bioEditText.setText(currentUser?.bio)
        binding.phoneEditText.setText(currentUser?.phone)
        binding.emailEditText.setText(currentUser?.email)

        binding.saveButton.setOnClickListener {
            val nickname = binding.nicknameEditText.text.toString()
            val bio = binding.bioEditText.text.toString()
            val phone = binding.phoneEditText.text.toString()
            val email = binding.emailEditText.text.toString()

            // 静默在后台更新
            viewModel.updateUserInfo(nickname, bio, email, phone)

            // 立即返回上一个界面
            finish()

        }

        CookAIApplication.accountRepository.currentUser.observe(this) {
            val avatarUrl = it?.avatar?.let {
                ConfigManager(this@ProfileActivity).getConfig().backend + it
            }
            binding.avatarImageView.load(avatarUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_default_avatar)
                error(R.drawable.ic_default_avatar)
            }
        }

        binding.avatarLayout.setOnClickListener {
            selectAndUploadAvatar()
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        // 清理协程，避免内存泄漏
        profileScope.launch {
            delay(2000)  // 等待 2 秒
            profileScope.cancel()
        }
    }

    private fun observeUpdateResult() {
        // 使用独立的 profileScope，而不是 lifecycleScope
        profileScope.launch {
            viewModel.updateResult.collect { result ->
                when (result) {
                    is ProfileViewModel.UpdateResult.Success -> {
                        Toast.makeText(
                            applicationContext,
                            MODIFY_SUCCESS,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    is ProfileViewModel.UpdateResult.Error -> {
                        Toast.makeText(
                            applicationContext,
                            ERROR_INTERNET,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }


    private fun selectAndUploadAvatar() {
        imagePickerHelper.selectImage { croppedFile ->
            // 上传头像
            try {
                uploadAvatar(croppedFile)
                Log.i("AVATAR TEST", "selectAndUploadAvatar")
            } catch (e: Exception) {
                Log.i("AVATAR TEST", "selectAndUploadAvatar: ${e.message}")
            }
        }
    }

    private fun uploadAvatar(file: File) {

        CookAIApplication.accountRepository.uploadAvatar(file, object : AccountRepository.RepositoryCallback<AvatarResponse> {
            override fun onSuccess(data: AvatarResponse) {
                Toast.makeText(this@ProfileActivity, UPLOAD_AVATAR_SUCCESS, Toast.LENGTH_SHORT).show()
            }

            override fun onError(message: String) {
                Toast.makeText(this@ProfileActivity, UPLOAD_AVATAR_ERROR, Toast.LENGTH_SHORT).show()
            }
        })
    }
}