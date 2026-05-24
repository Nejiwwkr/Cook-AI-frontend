package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT
import com.nejiwwkr.chatwithdeepseek.fork.BaseActivity
import com.nejiwwkr.chatwithdeepseek.fork.CookAIApplication
import com.nejiwwkr.chatwithdeepseek.fork.EMPTY_ACCOUNT_WARN
import com.nejiwwkr.chatwithdeepseek.fork.EMPTY_PASSWORD_WARN
import com.nejiwwkr.chatwithdeepseek.fork.INCONSISTENT_PASSWORD_WARN
import com.nejiwwkr.chatwithdeepseek.fork.INVALID_LENGTH_ACCOUNT_WARN
import com.nejiwwkr.chatwithdeepseek.fork.INVALID_LENGTH_PASSWORD_WARN
import com.nejiwwkr.chatwithdeepseek.fork.LOGIN_AUTO_FAIL
import com.nejiwwkr.chatwithdeepseek.fork.LOGIN_FAIL
import com.nejiwwkr.chatwithdeepseek.fork.LOGIN_PROCEED
import com.nejiwwkr.chatwithdeepseek.fork.LOGIN_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.LOGIN_TITLE
import com.nejiwwkr.chatwithdeepseek.fork.NICKNAME
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.REGISTER_FAIL
import com.nejiwwkr.chatwithdeepseek.fork.REGISTER_PROCEED
import com.nejiwwkr.chatwithdeepseek.fork.REGISTER_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.REGISTER_TITLE
import com.nejiwwkr.chatwithdeepseek.fork.data.repository.AccountRepository
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityLoginBinding
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.LoginResponse

class LoginActivity : BaseActivity() {
    private lateinit var binding: ActivityLoginBinding

    private var currentState  = 1 // 1 for login, 2 for signup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 检查是否已登录，尝试自动登录
        if (CookAIApplication.accountRepository.isLoggedIn()) {
            attemptAutoLogin()
        }

        setupClickListeners()
        //TODO reset  password / find password
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val account = binding.etAccount.text.toString()
            val password = binding.etPassword.text.toString()

            if (validateInput(account, password)) {
                when (currentState) {
                    1 -> performLogin(account, password)
                    2 -> {
                        val email = binding.etEmail.text.toString()
                        val phone = binding.etPhoneNumber.text.toString()
                        val passwordCheck = binding.etPasswordCheck.text.toString()
                        if (password != passwordCheck) {
                            showToast(INCONSISTENT_PASSWORD_WARN)
                            return@setOnClickListener
                        }
                        performRegister(account, password, phone, email)
                    }
                }

            }
        }

        binding.loginState.setOnClickListener {
            currentState = 1
            binding.loginState.setBackgroundResource(R.drawable.green_rect)
            binding.loginState.setTextColor(getColor(R.color.contrast_text))
            binding.signupState.setBackgroundResource(R.drawable.assist_message_background)
            binding.signupState.setTextColor(getColor(R.color.text_primary))
            binding.etEmail.visibility = View.GONE
            binding.etPhoneNumber.visibility = View.GONE
            binding.etPasswordCheck.visibility = View.GONE
            binding.title.text = LOGIN_TITLE
            binding.btnLogin.text = LOGIN_PROCEED
            binding.etAccount.hint = ACCOUNT
        }
        binding.signupState.setOnClickListener {
            currentState = 2
            binding.signupState.setBackgroundResource(R.drawable.green_rect)
            binding.signupState.setTextColor(getColor(R.color.contrast_text))
            binding.loginState.setBackgroundResource(R.drawable.assist_message_background)
            binding.loginState.setTextColor(getColor(R.color.text_primary))
            binding.etEmail.visibility = View.VISIBLE
            binding.etPhoneNumber.visibility = View.VISIBLE
            binding.etPasswordCheck.visibility = View.VISIBLE
            binding.title.text = REGISTER_TITLE
            binding.btnLogin.text = REGISTER_PROCEED
            binding.etAccount.hint = NICKNAME
        }
    }

    private fun performLogin(account: String, password: String) {
        showLoading()

        CookAIApplication.accountRepository.login(account, password,
            object : AccountRepository.LoginCallback {
                override fun onSuccess(loginResponse: LoginResponse) {
                    hideLoading()
                    showToast(LOGIN_SUCCESS)
                    navigateToMain()
                }

                override fun onError(message: String) {
                    hideLoading()
                    showToast(LOGIN_FAIL.format(message))
                }
            })
    }

    private fun performRegister(account: String, password: String, phone: String, email: String) {
        showLoading()

        CookAIApplication.accountRepository.register(account, password, email, phone,
            object : AccountRepository.RegisterCallback {
                override fun onSuccess(loginResponse: LoginResponse) {
                    hideLoading()
                    showToast(REGISTER_SUCCESS)
                    navigateToMain()
                }

                override fun onError(message: String) {
                    hideLoading()
                    showToast(REGISTER_FAIL.format(message))
                }
            })
    }

    private fun attemptAutoLogin() {
        showLoading()

        CookAIApplication.accountRepository.autoLogin(
            object : AccountRepository.LoginCallback {
                override fun onSuccess(loginResponse: LoginResponse) {
                    hideLoading()
                    navigateToMain()
                }

                override fun onError(message: String) {
                    hideLoading()
                    // 自动登录失败，停留在登录页面
                    showToast(LOGIN_AUTO_FAIL)
                }
            })
    }

    private fun validateInput(account: String, password: String): Boolean {
        when {
            account.isEmpty() -> {
                showToast(EMPTY_ACCOUNT_WARN)
                return false
            }
            password.isEmpty() -> {
                showToast(EMPTY_PASSWORD_WARN)
                return false
            }
            password.length < 6 || password.length > 20 -> {
                showToast(INVALID_LENGTH_PASSWORD_WARN)
                return false
            }
            account.length > 20 -> {
                showToast(INVALID_LENGTH_ACCOUNT_WARN)
                return false
            }
        }
        return true
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.btnLogin.isEnabled = true
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

        // 也可以显示在状态TextView上
        binding.tvStatus.apply {
            text = message
            visibility = View.VISIBLE
            // 3秒后隐藏
            postDelayed({
                visibility = View.GONE
            }, 3000)
        }
    }

    private fun navigateToMain() {
        // 跳转到主界面
        val intent = Intent(this, FrontActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}