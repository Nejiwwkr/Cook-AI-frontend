package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.os.Bundle
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.heytap.databaseengine.HeytapHealthApi
import com.heytap.databaseengine.apiv2.HResponse
import com.heytap.databaseengine.apiv2.auth.AuthResult
import com.heytap.databaseengine.apiv2.common.util.InstallUtils
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_HEYTAP_DISABLED
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_HEYTAP_ENABLED
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_HEYTAP_FORBIDDEN
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_HEYTAP_INSTALLED
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_HEYTAP_PERMITTED
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_HEYTAP_UNINSTALLED
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_RECHECK_DISABLED
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_RECHECK_ENABLED
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_STREAM_DISABLED
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_STREAM_ENABLED
import com.nejiwwkr.chatwithdeepseek.fork.BaseActivity
import com.nejiwwkr.chatwithdeepseek.fork.CANCEL
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_INSTALL_HEALTH
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_INSTALL_HEALTH_MESSAGE
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_INSTALL_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_PERMISSION
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_PERMISSION_ALLOWED
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_PERMISSION_ERROR
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_PERMISSION_ERROR_CANCELLED
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_PERMISSION_ERROR_LOGOUT
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_PERMISSION_MESSAGE
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_REVOKE_PERMISSION
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_REVOKE_PERMISSION_ERROR
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_REVOKE_PERMISSION_MESSAGE
import com.nejiwwkr.chatwithdeepseek.fork.HEYTAP_REVOKE_PERMISSION_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.PROCEED
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivitySettingBinding
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.AppConfig
import com.nejiwwkr.chatwithdeepseek.fork.utils.ConfigManager
import com.nejiwwkr.chatwithdeepseek.fork.utils.isHeyTapHealthInstalled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine


class SettingActivity : BaseActivity() {
    private lateinit var binding: ActivitySettingBinding
    private lateinit var configManager: ConfigManager

    private var currentLang = "zh"
    private var currentTheme = "default"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configManager = ConfigManager(this)
        loadCurrentConfig()

        fetchHeytap()

        setupUI()
    }

    private fun setupUI() {
        binding.streamDelaySetting.isVisible = binding.enableStream.isChecked
        binding.downloadContainer.isVisible = binding.enableHeytap.isChecked
        binding.permissionContainer.isVisible = binding.enableHeytap.isChecked

        binding.backButton.setOnClickListener { finish() }

        binding.delaySeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            @SuppressLint("DefaultLocale")
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.delayValueText.text = String.format("%d", progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.enableStream.setOnCheckedChangeListener { _, now ->
            binding.streamDelaySetting.isVisible = now
        }

        binding.languageSelection.setOnCheckedChangeListener { _, checkedId ->
            currentLang = when (checkedId) {
                R.id.zh -> "zh"
                R.id.ja -> "ja"
                R.id.ko -> "ko"
                R.id.ru -> "ru"
                R.id.ar -> "ar"
                R.id.fr -> "fr"
                R.id.es -> "es"
                else -> "en"
            }
        }

        binding.themeSelection.setOnCheckedChangeListener { _, checkedId ->
            currentTheme = when (checkedId) {
                R.id.light -> "light"
                R.id.default_theme -> "default"
                else -> "night"
            }
        }

        binding.saveButton.setOnClickListener {
            saveConfig()
            finish()
        }

        binding.streamContainer.setOnClickListener {
            binding.enableStream.isChecked = !binding.enableStream.isChecked
            binding.streamContainer.contentDescription = if (binding.enableStream.isChecked) ACCESSIBILITY_STREAM_ENABLED else ACCESSIBILITY_STREAM_DISABLED
        }
        binding.streamContainer.contentDescription = if (binding.enableStream.isChecked) ACCESSIBILITY_STREAM_ENABLED else ACCESSIBILITY_STREAM_DISABLED

        binding.recheckContainer.setOnClickListener {
            binding.disableAlert.isChecked = !binding.disableAlert.isChecked
            binding.recheckContainer.contentDescription = if (binding.disableAlert.isChecked) ACCESSIBILITY_RECHECK_ENABLED else ACCESSIBILITY_RECHECK_DISABLED
        }
        binding.recheckContainer.contentDescription = if (binding.disableAlert.isChecked) ACCESSIBILITY_RECHECK_ENABLED else ACCESSIBILITY_RECHECK_DISABLED

        binding.enableHeytapContainer.setOnClickListener {
            binding.enableHeytap.isChecked = !binding.enableHeytap.isChecked
            binding.enableHeytapContainer.contentDescription = if (binding.enableHeytap.isChecked) ACCESSIBILITY_HEYTAP_ENABLED else ACCESSIBILITY_HEYTAP_DISABLED
        }
        binding.enableHeytapContainer.contentDescription = if (binding.enableHeytap.isChecked) ACCESSIBILITY_HEYTAP_ENABLED else ACCESSIBILITY_HEYTAP_DISABLED


        binding.enableHeytap.setOnCheckedChangeListener { _, now ->
            binding.downloadContainer.isVisible = now
            binding.permissionContainer.isVisible = now
        }
        binding.downloadContainer.contentDescription = if (isHeyTapHealthInstalled()) ACCESSIBILITY_HEYTAP_INSTALLED else ACCESSIBILITY_HEYTAP_UNINSTALLED

        binding.downloadContainer.setOnClickListener {
            if (!isHeyTapHealthInstalled()) {
                AlertDialog.Builder(this)
                    .setTitle(HEYTAP_INSTALL_HEALTH)
                    .setMessage(HEYTAP_INSTALL_HEALTH_MESSAGE)
                    .setPositiveButton(PROCEED) { _, _ ->
                        InstallUtils.DownloadApp(this)
                    }
                    .setNegativeButton(CANCEL) { _, _ -> }.show()
            } else {
                Toast.makeText(this@SettingActivity, HEYTAP_INSTALL_SUCCESS, Toast.LENGTH_SHORT).show()
            }
        }

        binding.permissionContainer.contentDescription = if (binding.checkboxPermitted.isChecked) ACCESSIBILITY_HEYTAP_PERMITTED else ACCESSIBILITY_HEYTAP_FORBIDDEN
        binding.permissionContainer.setOnClickListener {
            if (!binding.checkboxPermitted.isChecked) {
                // 申请权限
                AlertDialog.Builder(this@SettingActivity)
                    .setTitle(HEYTAP_PERMISSION)
                    .setMessage(HEYTAP_PERMISSION_MESSAGE)
                    .setPositiveButton(PROCEED) { _, _ ->
                        lifecycleScope.launch(Dispatchers.Main) {
                            val (success, code) = requestPermission()
                            if (success) {
                                binding.checkboxPermitted.isChecked = true
                                binding.permissionContainer.contentDescription = ACCESSIBILITY_HEYTAP_PERMITTED
                                Toast.makeText(this@SettingActivity, HEYTAP_PERMISSION_ALLOWED, Toast.LENGTH_SHORT).show()
                            } else {
                                val hint = when (code) {
                                    100004 -> HEYTAP_PERMISSION_ERROR_LOGOUT
                                    100014 -> HEYTAP_PERMISSION_ERROR_CANCELLED
                                    else   -> HEYTAP_PERMISSION_ERROR
                                }
                                Toast.makeText(this@SettingActivity, hint, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton(CANCEL) { _, _ -> }.show()
            } else {
                // 撤销权限
                AlertDialog.Builder(this@SettingActivity)
                    .setTitle(HEYTAP_REVOKE_PERMISSION)
                    .setMessage(HEYTAP_REVOKE_PERMISSION_MESSAGE)
                    .setPositiveButton(PROCEED) { _, _ ->
                        lifecycleScope.launch(Dispatchers.Main) {
                            val success = revokePermission()
                            binding.checkboxPermitted.isChecked = false
                            binding.permissionContainer.contentDescription = ACCESSIBILITY_HEYTAP_FORBIDDEN
                            if (success) {
                                Toast.makeText(this@SettingActivity, HEYTAP_REVOKE_PERMISSION_SUCCESS, Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this@SettingActivity, HEYTAP_REVOKE_PERMISSION_ERROR, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton(CANCEL) { _, _ -> }.show()
            }
        }
    }

    @SuppressLint("DefaultLocale")
    private fun loadCurrentConfig() {
        val config = configManager.getConfig()
        currentLang = config.language
        currentTheme = config.theme

        binding.backendIPEditText.setText(config.backend)
        binding.delaySeekBar.progress = (config.delay)
        binding.delayValueText.text = String.format("%d", config.delay)
        binding.userNameEditText.setText(config.userName)

        binding.languageSelection.clearCheck()
        val targetButtonId = when(currentLang) {
            "zh" -> R.id.zh
            "ja" -> R.id.ja
            "ko" -> R.id.ko
            "ru" -> R.id.ru
            "ar" -> R.id.ar
            "es" -> R.id.es
            "fr" -> R.id.fr
            else -> R.id.en
        }
        binding.languageSelection.check(targetButtonId)

        binding.themeSelection.clearCheck()
        val themeButtonId = when(currentTheme) {
            "light" -> R.id.light
            "default" -> R.id.default_theme
            else -> R.id.night
        }
        binding.themeSelection.check(themeButtonId)

        binding.enableStream.isChecked = config.stream
        binding.disableAlert.isChecked = config.disableAlert

        binding.enableHeytap.isChecked = config.enableHeytap
        binding.checkboxDownloaded.isChecked = isHeyTapHealthInstalled()
    }

    private fun saveConfig() {
        val newMode = when (currentTheme) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "night" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(newMode)

        val newConfig = AppConfig(
            userName = binding.userNameEditText.text.toString().trim(),
            backend = binding.backendIPEditText.text.toString().trim(),
            language = currentLang,
            stream = binding.enableStream.isChecked,
            delay = binding.delaySeekBar.progress,
            disableAlert = binding.disableAlert.isChecked,
            theme = currentTheme,
            enableHeytap = binding.enableHeytap.isChecked,
        )
        configManager.saveConfig(newConfig)
    }

    private fun fetchHeytap() {
        lifecycleScope.launch(Dispatchers.Main) {
            try {
                val result = suspendCoroutine { continuation ->
                    HeytapHealthApi.getInstance()
                        .authorityApi()
                        .valid(object : HResponse<List<String?>> {
                            override fun onSuccess(scopeList: List<String?>) {
                                continuation.resume(scopeList)
                            }
                            override fun onFailure(errorCode: Int) {
                                continuation.resume(null)
                            }
                        })
                }
                binding.checkboxPermitted.isChecked = result?.isNotEmpty() == true
            } catch (e: Exception) {
                binding.checkboxPermitted.isChecked = false
            }
        }
    }
    private suspend fun revokePermission(): Boolean = suspendCoroutine { continuation ->
        HeytapHealthApi.getInstance()
            .authorityApi()
            .revoke(object : HResponse<List<Any?>?> {
                override fun onSuccess(objectList: List<Any?>?) {
                    continuation.resume(true)
                }

                override fun onFailure(errorCode: Int) {
                    continuation.resume(false)
                }
            })
    }

    private suspend fun requestPermission(): Pair<Boolean,Int?> = suspendCoroutine { continuation ->
        HeytapHealthApi.getInstance().authorityApi()
            .request(this@SettingActivity, object : HResponse<AuthResult?> {
                override fun onSuccess(authResult: AuthResult?) {
                    continuation.resume(Pair(true, 200))
                }

                override fun onFailure(i: Int) {
                    continuation.resume(Pair(false, i))
                }
            })
    }
    override fun onResume() {
        super.onResume()

        if (isHeyTapHealthInstalled()) {
            HeytapHealthApi.init(this)
        }

        binding.checkboxDownloaded.isChecked = isHeyTapHealthInstalled()
        binding.downloadContainer.contentDescription = if (isHeyTapHealthInstalled()) ACCESSIBILITY_HEYTAP_INSTALLED else ACCESSIBILITY_HEYTAP_UNINSTALLED

    }
}