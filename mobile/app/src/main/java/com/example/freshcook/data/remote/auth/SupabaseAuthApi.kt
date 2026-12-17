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

/** Email and password payload for the Supabase token endpoint. */
@Serializable
data class AuthCredentialsDto(
    val email: String,
    val password: String,
)

/** Registration payload for Supabase Auth. */
@Serializable
data class SignupDto(
    val email: String,
    val password: String,
    val data: Map<String, String>,
)

/** Email payload for a Supabase password recovery request. */
@Serializable
data class RecoverDto(
    val email: String,
)

/** Payload for requesting a replacement signup confirmation message. */
@Serializable
data class ResendConfirmationDto(
    val email: String,
    val type: String,
)

/** Payload containing an email OTP and its verification purpose. */
@Serializable
data class VerifyEmailCodeDto(
    val email: String,
    val token: String,
    val type: String,
)

/** New password payload for the authenticated user endpoint. */
@Serializable
data class ChangePasswordDto(
    val password: String,
)

/** Refresh token payload for renewing a Supabase session. */
@Serializable
data class RefreshDto(
    @SerialName("refresh_token") val refreshToken: String,
)

/** Payload for updating Supabase account metadata. */
@Serializable
data class UpdateAccountDto(
    val data: Map<String, String>,
)

/** Serialized user information returned by Supabase Auth. */
@Serializable
data class AuthUserDto(
    val id: String,
    val email: String? = null,
    @SerialName("user_metadata") val metadata: JsonObject = JsonObject(emptyMap()),
    @SerialName("email_confirmed_at") val emailConfirmedAt: String? = null,
)

/** Serialized authentication response containing user and session information. */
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

/** Serialized error fields returned by Supabase Auth. */
@Serializable
data class AuthApiErrorDto(
    val message: String? = null,
    val msg: String? = null,
    val code: Int? = null,
    @SerialName("error_code") val errorCode: String? = null,
)

/** Retrofit contract for Supabase Auth and related account endpoints. */
interface SupabaseAuthApi {
    /** Authenticates using the supplied credentials. */
    @POST("auth/v1/token")
    suspend fun signIn(
        @Query("grant_type") type: String = "password",
        @Body credentials: AuthCredentialsDto,
    ): AuthResponseDto

    /** Submits a refresh token to the Supabase token endpoint. */
    @POST("auth/v1/token")
    suspend fun refresh(
        @Query("grant_type") type: String = "refresh_token",
        @Body refresh: RefreshDto,
    ): AuthResponseDto

    /** Submits account registration to the authentication endpoint. */
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Body registration: SignupDto,
    ): AuthResponseDto

    /** Requests a password recovery message. */
    @POST("auth/v1/recover")
    suspend fun recover(
        @Body body: RecoverDto,
    )

    /** Requests a replacement signup confirmation email. */
    @POST("auth/v1/resend")
    suspend fun resendConfirmation(
        @Body body: ResendConfirmationDto,
    )

    /** Submits an email code to the verification endpoint. */
    @POST("auth/v1/verify")
    suspend fun verifyEmailCode(
        @Body body: VerifyEmailCodeDto,
    ): AuthResponseDto

    /** Sends a password update with the explicitly supplied authorization header. */
    @PUT("auth/v1/user")
    suspend fun changePassword(
        @Header("Authorization") authorization: String,
        @Body changes: ChangePasswordDto,
    ): AuthUserDto

    /** Requests the authenticated user from Supabase. */
    @GET("auth/v1/user")
    suspend fun getUser(): AuthUserDto

    /** Sends account metadata changes to Supabase. */
    @PUT("auth/v1/user")
    suspend fun updateUser(
        @Body changes: UpdateAccountDto,
    ): AuthUserDto

    /** Updates the user profile name. */
    @Headers("Prefer: return=minimal")
    @PATCH("rest/v1/profiles")
    suspend fun updateProfileName(
        @Query("auth_user_id") userFilter: String,
        @Body body: Map<String, String>,
    )

    /** Requests deletion of the authenticated account. */
    @DELETE("functions/v1/delete-account")
    suspend fun deleteAccount()

    /** Signs out the authenticated user. */
    @POST("auth/v1/logout")
    suspend fun signOut(
        @Query("scope") scope: String = "local",
    )
}
