package com.bereydev.donogi.data.network

import com.bereydev.donogi.data.network.model.AdvertisementDto
import com.bereydev.donogi.data.network.model.AdvertisementPaginationResponseDto
import com.bereydev.donogi.data.network.model.AdvertisementRequestDto
import com.bereydev.donogi.data.network.model.CreateUserRequestDto
import com.bereydev.donogi.data.network.model.NotifiedAdvertisementDto
import com.bereydev.donogi.data.network.model.UpdateUserDto
import com.bereydev.donogi.data.network.model.UpdateUserLanguageDto
import com.bereydev.donogi.data.network.model.UserDto
import com.bereydev.donogi.data.network.model.UserLanguageDto
import com.bereydev.donogi.data.network.model.auth.LoginRequest
import com.bereydev.donogi.data.network.model.auth.LoginResponse
import com.bereydev.donogi.data.network.model.auth.RefreshTokenRequest
import com.bereydev.donogi.data.network.model.auth.RegisterRequest
import com.bereydev.donogi.data.network.model.auth.RegisterResponse
import com.bereydev.donogi.data.network.model.chat.ConversationDto
import com.bereydev.donogi.data.network.model.chat.ConversationListDto
import com.bereydev.donogi.data.network.model.chat.EmptyConversationDto
import com.bereydev.donogi.data.network.model.chat.MessageDto
import com.bereydev.donogi.data.network.model.chat.MessageRequest
import com.bereydev.donogi.data.network.model.iap.PaymentDto
import com.bereydev.donogi.data.network.model.iap.PaymentRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface DoNogiApi {

    @DELETE("advertisements/{id}/archive")
    suspend fun deleteAdvertisement(
        @Path("id") id: String,
    ) : Response<Unit>

    @GET("advertisements")
    suspend fun getAdvertisements(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("withFoundPets") withFoundPets: Boolean = false,
        @Query("breed") breed: String? = null,
        @Query("colors") colors: List<String>? = null,
        @Query("petSize") petSize: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("lostDate") lostDate: String? = null,
        @Query("adType") adType: String? = null,
        @Query("authorUsername") authorUsername: String? = null,
        @Query("petType") petType: String? = null,
        @Query("gender") gender: String? = null
    ) : Response<AdvertisementPaginationResponseDto>

    @GET("advertisements/me")
    suspend fun getMyAdvertisements() : Response<List<AdvertisementDto>>

    @GET("advertisements/{id}")
    suspend fun getAdvertisement(
        @Path("id") id: String,
    ) : Response<AdvertisementDto>

    @POST("advertisements")
    suspend fun addAdvertisement(
        @Query("authorId") authorId: String,
        @Body advertisementRequestDto: AdvertisementRequestDto
    ) : Response<AdvertisementDto>

    @Multipart
    @POST("advertisements/{id}/picture")
    suspend fun uploadAdvertisementPictures(
        @Path("id") id: String,
        @Part pictures: List<MultipartBody.Part>
    ) : Response<AdvertisementDto>

    @PUT("advertisements/{id}")
    suspend fun updateAdvertisement(
        @Path("id") id: String,
        @Body advertisementRequestDto: AdvertisementRequestDto
    ) : Response<AdvertisementDto>

    @PUT("advertisements/{id}/pet-found")
    suspend fun markAdvertisementFound(
        @Path("id") id: String,
    ) : Response<AdvertisementDto>

    @DELETE("users/archive")
    suspend fun deleteUser() : Response<Unit>

    @GET("users/me")
    suspend fun getCurrentUser() : Response<UserDto>

    @PUT("users/me")
    suspend fun updateUser(
        @Body updateUserDto: UpdateUserDto
    ) : Response<UserDto>

    @PUT("users/me/language")
    suspend fun updateUserLanguage(
        @Body updateUserDto: UpdateUserLanguageDto
    ) : Response<UserLanguageDto>

    @GET("utils/generate-unique-username")
    suspend fun generateUniqueUsername(): Response<String>

    // AUTH SECTION
    @POST("auth/visitor")
    suspend fun authCreateUser(
        @Body createUserRequestDto: CreateUserRequestDto
    ): Response<LoginResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body refreshToken: RefreshTokenRequest
    ): Response<LoginResponse>
    @POST("auth/email/login")
    suspend fun loginWithEmail(
        @Body loginRequest: LoginRequest
    ): Response<LoginResponse>

    @POST("auth/email/register")
    suspend fun registerWithEmail(
        @Body registerRequest: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<Unit>

    // CHAT SECTION
    @POST("conversations/{id}")
    suspend fun sendMessage(
        @Path("id") conversationId: String,
        @Body message: MessageRequest
    ): Response<MessageDto>

    @POST("advertisements/{advertisementId}/conversation")
    suspend fun createEmptyConversation(
        @Path("advertisementId") advertisementId: String
    ): Response<EmptyConversationDto>

    @POST("conversations/{conversationId}/read")
    suspend fun markConversationAsRead(
        @Path("conversationId") conversationId: String
    ): Response<Unit>

    @GET("conversations")
    suspend fun getConversations(): Response<List<ConversationListDto>>

    @GET("conversations/{id}")
    suspend fun getConversation(
        @Path("id") conversationId: String
    ): Response<ConversationDto>

    @GET("notified-ads")
    suspend fun getNotifiedAds(): Response<List<NotifiedAdvertisementDto>>

    // Monetization
    @POST("payment/checkout")
    suspend fun fetchPaymentInfo(
        @Body paymentRequestBody: PaymentRequest,
    ): Response<PaymentDto>
}
