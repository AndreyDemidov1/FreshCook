package com.example.freshcook.data.remote.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

@Serializable
data class AuthCredentialsDto(
    val email: String,
    val password: String,
)

@Serializable
data class SignupDto(
    val email: String,
    val password: String,
    val data: Map<String, String>,
)

@Serializable
data class RecoverDto(
    val email: String,
)

@Serializable
data class ResendConfirmationDto(
    val email: String,
    val type: String,
)

@Serializable
data class VerifyEmailCodeDto(
    val email: String,
    val token: String,
    val type: String,
)

@Serializable
data class ChangePasswordDto(
    val password: String,
)

@Serializable
data class RefreshDto(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class UpdateAccountDto(
    val data: Map<String, String>,
)

@Serializable
data class AuthUserDto(
    val id: String,
    val email: String? = null,
    @SerialName("user_metadata") val metadata: JsonObject = JsonObject(emptyMap()),
    @SerialName("email_confirmed_at") val emailConfirmedAt: String? = null,
)

@Serializable
data class AuthResponseDto(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("expires_in") val expiresIn: Long = 3600,
    val user: AuthUserDto? = null,
    // В зависимости от настроек Supabase регистрация возвращает user без токенов.
    val id: String? = null,
    val email: String? = null,
    @SerialName("user_metadata") val metadata: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class AuthApiErrorDto(
    val message: String? = null,
    val msg: String? = null,
    val code: Int? = null,
    @SerialName("error_code") val errorCode: String? = null,
)

interface SupabaseAuthApi {
    @POST("auth/v1/token")
    suspend fun signIn(
        @Query("grant_type") type: String = "password",
        @Body credentials: AuthCredentialsDto,
    ): AuthResponseDto

    @POST("auth/v1/token")
    suspend fun refresh(
        @Query("grant_type") type: String = "refresh_token",
        @Body refresh: RefreshDto,
    ): AuthResponseDto

    @POST("auth/v1/signup")
    suspend fun signUp(
        @Body registration: SignupDto,
    ): AuthResponseDto

    @POST("auth/v1/recover")
    suspend fun recover(
        @Body body: RecoverDto,
    )

    @POST("auth/v1/resend")
    suspend fun resendConfirmation(
        @Body body: ResendConfirmationDto,
    )

    @POST("auth/v1/verify")
    suspend fun verifyEmailCode(
        @Body body: VerifyEmailCodeDto,
    ): AuthResponseDto

    @PUT("auth/v1/user")
    suspend fun changePassword(
        @Header("Authorization") authorization: String,
        @Body changes: ChangePasswordDto,
    ): AuthUserDto

    @GET("auth/v1/user")
    suspend fun getUser(): AuthUserDto

    @PUT("auth/v1/user")
    suspend fun updateUser(
        @Body changes: UpdateAccountDto,
    ): AuthUserDto

    @Headers("Prefer: return=minimal")
    @PATCH("rest/v1/profiles")
    suspend fun updateProfileName(
        @Query("auth_user_id") userFilter: String,
        @Body body: Map<String, String>,
    )

    @DELETE("functions/v1/delete-account")
    suspend fun deleteAccount()

    @POST("auth/v1/logout")
    suspend fun signOut(
        @Query("scope") scope: String = "local",
    )
}
