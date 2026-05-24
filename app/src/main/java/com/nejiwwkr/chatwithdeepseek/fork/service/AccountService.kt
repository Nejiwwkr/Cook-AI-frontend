package com.nejiwwkr.chatwithdeepseek.fork.service


import com.google.gson.annotations.SerializedName
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ApiResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.LoginResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.User
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface AccountService {
    /**
     * 用户注册
     */
    @POST("api/user/register")
    fun register(
        @Body request: RegisterRequest
    ): Call<LoginResponse>

    /**
     * 用户登录
     */
    @POST("api/user/login")
    fun login(
        @Body request: LoginRequest
    ): Call<LoginResponse>

    /**
     * 获取当前用户信息
     */
    @GET("api/user/info")
    fun getCurrentUserInfo(
    ): Call<ApiResponse<UserResponse>>

    /**
     * 获取指定用户信息
     */
    @GET("api/user/info/{uid}")
    fun getUserInfo(
        @Path("uid") uid: Int
    ): Call<ApiResponse<UserResponse>>

    /**
     * 修改用户信息
     */
    @PUT("api/user/info")
    fun updateUserInfo(
        @Body request: UpdateUserRequest
    ): Call<ApiResponse<UserResponse>>

    /**
     * 修改密码
     */
    @POST("api/user/change-password")
    fun changePassword(
        @Body request: ChangePasswordRequest
    ): Call<ApiResponse<Any>>

    /**
     * 上传头像
     */
    @Multipart
    @POST("api/upload/avatar")
    fun uploadAvatar(
        @Part file: MultipartBody.Part
    ): Call<ApiResponse<AvatarResponse>>

    /**
     * 移除头像
     */
    @POST("api/upload/remove-avatar")
    fun removeAvatar(
    ): Call<ApiResponse<Any>>

    /**
     * 获取用户统计信息
     */
    @GET("api/user/stats")
    fun getUserStats(
    ): Call<ApiResponse<UserStatsResponse>>

    /**
     * 刷新 Token
     */
    @POST("api/user/refresh")
    fun refreshToken(
        @Header("Authorization") refreshToken: String
    ): Call<ApiResponse<TokenRefreshResponse>>
}

// 请求体数据类
data class RegisterRequest(
    val nickname: String,
    val password: String,
    val email: String?,
    val phone: String?
)

data class LoginRequest(
    val account: String,
    val password: String
)

data class UpdateUserRequest(
    val nickname: String?,
    val bio: String?,
    val email: String?,
    val phone: String?
)

data class ChangePasswordRequest(
    val old_password: String,
    val new_password: String
)

// 响应体数据类
data class UserResponse(
    val user: User
)

data class AvatarResponse(
    @SerializedName("avatar_url")
    val avatarUrl: String,
    val uid: Int,
    val nickname: String
)

data class UserStatsResponse(
    val stats: UserStats
)

data class UserStats(
    val uid: Int,
    val nickname: String,
    val experience: Int,
    val level: Int,
    @SerializedName("next_level_experience")
    val nextLevelExperience: Int,
    @SerializedName("days_since_registration")
    val daysSinceRegistration: Int
)

// Token 刷新响应
data class TokenRefreshResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String
)