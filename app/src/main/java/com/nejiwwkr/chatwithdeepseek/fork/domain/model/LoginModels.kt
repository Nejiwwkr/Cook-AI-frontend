package com.nejiwwkr.chatwithdeepseek.fork.domain.model

import com.google.gson.annotations.SerializedName

data class User(
    val uid: Int,

    val nickname: String,

    val email: String?,

    val phone: String?,

    val avatar: String,

    val bio: String,

    val experience: Int,

    val level: Int,

    val status: Int,

    @SerializedName("created_at")
    val createdAt: String
)

data class LoginResponse(
    val code: Int,

    val message: String,

    val data: LoginData?
)

data class LoginData(
    val user: User,

    @SerializedName("access_token")
    val accessToken: String,

    @SerializedName("refresh_token")
    val refreshToken: String,
)


data class ApiResponse<T>(
    val code: Int,

    val message: String,

    @SerializedName("data")
    val data: T?
)