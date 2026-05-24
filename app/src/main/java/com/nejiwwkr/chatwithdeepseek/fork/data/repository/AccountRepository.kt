package com.nejiwwkr.chatwithdeepseek.fork.data.repository

import android.app.Application
import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_AUTO_LOGIN_FAIL
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_CHANGE_PASSWORD_FAILED
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_GET_USER_INFO_FAILED
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_LOGIN_FAILED
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_LOGIN_FAILED_DATA_EMPTY
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_NETWORK_CONNECTION_FAILED
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_NETWORK_REQUEST_FAILED
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_REFRESH_TOKEN_EMPTY
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_TOKEN_REFRESH_FAILED
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_UPDATE_USER_INFO_FAILED
import com.nejiwwkr.chatwithdeepseek.fork.ACCOUNT_UPLOAD_AVATAR_FAILED
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ApiResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.LoginData
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.LoginResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.User
import com.nejiwwkr.chatwithdeepseek.fork.service.AccountService
import com.nejiwwkr.chatwithdeepseek.fork.service.AvatarResponse
import com.nejiwwkr.chatwithdeepseek.fork.service.ChangePasswordRequest
import com.nejiwwkr.chatwithdeepseek.fork.service.LoginRequest
import com.nejiwwkr.chatwithdeepseek.fork.service.RegisterRequest
import com.nejiwwkr.chatwithdeepseek.fork.service.TokenRefreshResponse
import com.nejiwwkr.chatwithdeepseek.fork.service.UpdateUserRequest
import com.nejiwwkr.chatwithdeepseek.fork.service.UserResponse
import com.nejiwwkr.chatwithdeepseek.fork.utils.SessionManager
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

//TODO translation

class AccountRepository(
    private val accountService: AccountService,
    private val sessionManager: SessionManager,
    context: Application
) {
    val ctx: Context = context.applicationContext
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    // 登录回调接口
    interface LoginCallback {
        fun onSuccess(loginResponse: LoginResponse)
        fun onError(message: String)
    }

    // 注册回调接口
    interface RegisterCallback {
        fun onSuccess(loginResponse: LoginResponse)
        fun onError(message: String)
    }

    // 通用回调接口 - 改名为 RepositoryCallback 避免与 retrofit2.Callback 冲突
    interface RepositoryCallback<T> {
        fun onSuccess(data: T)
        fun onError(message: String)
    }

    /**
     * 用户登录
     */
    fun login(account: String, password: String, callback: LoginCallback) {
        val request = LoginRequest(account, password)

        accountService.login(request).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse?.code == 200) {
                        loginResponse.data?.let { data ->
                            // 保存登录信息
                            sessionManager.saveLoginSession(
                                data.user,
                                data.accessToken,
                                data.refreshToken,
                                password
                            )

                            _currentUser.postValue(data.user)

                            callback.onSuccess(loginResponse)
                        } ?: callback.onError(ctx.ACCOUNT_LOGIN_FAILED_DATA_EMPTY)
                    } else {
                        callback.onError(loginResponse?.message ?: ctx.ACCOUNT_LOGIN_FAILED)
                    }
                } else {
                    callback.onError(ctx.ACCOUNT_NETWORK_REQUEST_FAILED.format(response.code()))
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                callback.onError(t.message ?: ctx.ACCOUNT_NETWORK_CONNECTION_FAILED)
            }
        })
    }

    /**
     * 自动登录（使用保存的账号密码）
     */
    fun autoLogin(callback: LoginCallback) {
        val nickname = sessionManager.getLastLoginNickname()
        val password = sessionManager.getLastLoginPassword()

        if (!nickname.isNullOrEmpty() && !password.isNullOrEmpty()) {
            login(nickname, password, callback)
        } else {
            callback.onError(ctx.ACCOUNT_AUTO_LOGIN_FAIL)
        }
    }

    /**
     * 用户注册
     */
    fun register(
        nickname: String,
        password: String,
        email: String?,
        phone: String?,
        callback: RegisterCallback
    ) {
        val request = RegisterRequest(nickname, password, email, phone)

        accountService.register(request).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse?.code == 200) {
                        loginResponse.data?.let { data ->
                            // 注册成功后自动登录，保存信息
                            sessionManager.saveLoginSession(
                                data.user,
                                data.accessToken,
                                data.refreshToken,
                                password
                            )

                            _currentUser.postValue(data.user)

                            callback.onSuccess(loginResponse)
                        } ?: callback.onError(ctx.ACCOUNT_LOGIN_FAILED_DATA_EMPTY)
                    } else {
                        callback.onError(loginResponse?.message ?: ctx.ACCOUNT_LOGIN_FAILED)
                    }
                } else {
                    callback.onError(ctx.ACCOUNT_NETWORK_REQUEST_FAILED.format(response.code()))
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                callback.onError(t.message ?: ctx.ACCOUNT_NETWORK_CONNECTION_FAILED)
            }
        })
    }

    /**
     * 获取当前用户信息
     */
    fun getCurrentUserInfo(callback: RepositoryCallback<User>) {
        // 不需要手动添加 Token，TokenAuthInterceptor 会自动处理
        accountService.getCurrentUserInfo().enqueue(object : Callback<ApiResponse<UserResponse>> {
            override fun onResponse(
                call: Call<ApiResponse<UserResponse>>,
                response: Response<ApiResponse<UserResponse>>
            ) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200) {
                        apiResponse.data?.user?.let { user ->
                            // 更新本地保存的用户信息
                            sessionManager.updateUser(user)
                            callback.onSuccess(user)
                        } ?: callback.onError(ctx.ACCOUNT_GET_USER_INFO_FAILED)
                    } else {
                        callback.onError(apiResponse?.message ?: ctx.ACCOUNT_GET_USER_INFO_FAILED)
                    }
                } else {
                    callback.onError(ctx.ACCOUNT_NETWORK_REQUEST_FAILED.format(response.code()))
                }
            }

            override fun onFailure(call: Call<ApiResponse<UserResponse>>, t: Throwable) {
                callback.onError(t.message ?: ctx.ACCOUNT_NETWORK_CONNECTION_FAILED)
            }
        })
    }

    /**
     * 更新用户信息
     */
    fun updateUserInfo(
        nickname: String?,
        bio: String?,
        email: String?,
        phone: String?,
        callback: RepositoryCallback<User>
    ) {
        val request = UpdateUserRequest(nickname, bio, email, phone)

        // 不需要手动添加 Token，TokenAuthInterceptor 会自动处理
        accountService.updateUserInfo(request).enqueue(object : Callback<ApiResponse<UserResponse>> {
            override fun onResponse(
                call: Call<ApiResponse<UserResponse>>,
                response: Response<ApiResponse<UserResponse>>
            ) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200) {
                        apiResponse.data?.user?.let { user ->
                            // 更新本地保存的用户信息
                            sessionManager.updateUser(user)

                            _currentUser.postValue(user)

                            callback.onSuccess(user)
                        } ?: callback.onError(ctx.ACCOUNT_UPDATE_USER_INFO_FAILED)
                    } else {
                        callback.onError(apiResponse?.message ?: ctx.ACCOUNT_UPDATE_USER_INFO_FAILED)
                    }
                } else {
                    callback.onError(ctx.ACCOUNT_NETWORK_REQUEST_FAILED.format(response.code()))
                }
            }

            override fun onFailure(call: Call<ApiResponse<UserResponse>>, t: Throwable) {
                callback.onError(t.message ?: ctx.ACCOUNT_NETWORK_CONNECTION_FAILED)
            }
        })
    }

    /**
     * 修改密码
     */
    fun changePassword(
        oldPassword: String,
        newPassword: String,
        callback: RepositoryCallback<Any>
    ) {
        val request = ChangePasswordRequest(oldPassword, newPassword)

        // 不需要手动添加 Token，TokenAuthInterceptor 会自动处理
        accountService.changePassword(request).enqueue(object : Callback<ApiResponse<Any>> {
            override fun onResponse(
                call: Call<ApiResponse<Any>>,
                response: Response<ApiResponse<Any>>
            ) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200) {
                        callback.onSuccess(apiResponse.data ?: Any())
                    } else {
                        callback.onError(apiResponse?.message ?: ctx.ACCOUNT_CHANGE_PASSWORD_FAILED)
                    }
                } else {
                    callback.onError(ctx.ACCOUNT_NETWORK_REQUEST_FAILED.format(response.code()))
                }
            }

            override fun onFailure(call: Call<ApiResponse<Any>>, t: Throwable) {
                callback.onError(t.message ?: ctx.ACCOUNT_NETWORK_CONNECTION_FAILED)
            }
        })
    }

    /**
     * 上传头像
     */
    fun uploadAvatar(imageFile: File, callback: RepositoryCallback<AvatarResponse>) {
        val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("file", imageFile.name, requestFile)

        // 不需要手动添加 Token，TokenAuthInterceptor 会自动处理
        accountService.uploadAvatar(body).enqueue(object : Callback<ApiResponse<AvatarResponse>> {
            override fun onResponse(
                call: Call<ApiResponse<AvatarResponse>>,
                response: Response<ApiResponse<AvatarResponse>>
            ) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200) {
                        apiResponse.data?.let { avatarResponse ->
                            // 更新本地用户信息中的头像
                            sessionManager.getCurrentUser()?.let { user ->
                                val updatedUser = user.copy(avatar = avatarResponse.avatarUrl)
                                sessionManager.updateUser(updatedUser)

                                _currentUser.postValue(updatedUser)

                            }
                            callback.onSuccess(avatarResponse)
                        } ?: callback.onError(ctx.ACCOUNT_UPLOAD_AVATAR_FAILED)
                    } else {
                        callback.onError(apiResponse?.message ?: ctx.ACCOUNT_UPLOAD_AVATAR_FAILED)
                    }
                } else {
                    callback.onError(ctx.ACCOUNT_NETWORK_REQUEST_FAILED.format(response.code()))
                }
            }

            override fun onFailure(call: Call<ApiResponse<AvatarResponse>>, t: Throwable) {
                callback.onError(t.message ?: ctx.ACCOUNT_NETWORK_CONNECTION_FAILED)
            }
        })
    }

    /**
     * 退出登录
     */
    fun logout() {
        sessionManager.clearSession()

        _currentUser.postValue(null)
    }

    /**
     * 刷新 Token（手动调用，可选）
     */
    fun refreshToken(callback: RepositoryCallback<LoginData>) {
        if (!sessionManager.isTokenExpired()) return

        val refreshToken = sessionManager.getRefreshToken()
        if (refreshToken.isNullOrEmpty()) {
            callback.onError(ctx.ACCOUNT_REFRESH_TOKEN_EMPTY)
            return
        }

        accountService.refreshToken("Bearer $refreshToken").enqueue(object : Callback<ApiResponse<TokenRefreshResponse>> {
            override fun onResponse(
                call: Call<ApiResponse<TokenRefreshResponse>>,
                response: Response<ApiResponse<TokenRefreshResponse>>
            ) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200 && apiResponse.data != null) {
                        // 更新本地保存的 tokens
                        sessionManager.updateTokens(
                            apiResponse.data.accessToken,
                            apiResponse.data.refreshToken
                        )
                        // 构造 LoginData 返回
                        val loginData = LoginData(
                            user = sessionManager.getCurrentUser() ?: User(0, "", null, null, "", "", 0, 0, 0, ""),
                            accessToken = apiResponse.data.accessToken,
                            refreshToken = apiResponse.data.refreshToken
                        )
                        callback.onSuccess(loginData)
                    } else {
                        callback.onError(apiResponse?.message ?: ctx.ACCOUNT_TOKEN_REFRESH_FAILED)
                    }
                } else {
                    callback.onError(ctx.ACCOUNT_NETWORK_REQUEST_FAILED.format(response.code()))
                }
            }

            override fun onFailure(call: Call<ApiResponse<TokenRefreshResponse>>, t: Throwable) {
                callback.onError(t.message ?: ctx.ACCOUNT_NETWORK_CONNECTION_FAILED)
            }
        })
    }

    /**
     * 检查是否已登录
     */
    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    /**
     * 获取当前用户
     */
    fun getCurrentUser(): User? = sessionManager.getCurrentUser()

    init {
        _currentUser.postValue(sessionManager.getCurrentUser())
    }
}