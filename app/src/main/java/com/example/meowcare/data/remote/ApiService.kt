package com.example.meowcare.data.remote

import com.example.meowcare.data.model.Admin
import com.example.meowcare.data.model.Hewan
import com.example.meowcare.data.model.HewanRequest
import com.example.meowcare.data.model.Layanan
import com.example.meowcare.data.model.LayananRequest
import com.example.meowcare.data.model.LoginRequest
import com.example.meowcare.data.model.LoginResponse
import com.example.meowcare.data.model.MessageResponse
import com.example.meowcare.data.model.Pelanggan
import com.example.meowcare.data.model.PelangganRequest
import com.example.meowcare.data.model.ProfilRequest
import com.example.meowcare.data.model.RefreshRequest
import com.example.meowcare.data.model.RegisterRequest
import com.example.meowcare.data.model.Reservasi
import com.example.meowcare.data.model.ReservasiRequest
import com.example.meowcare.data.model.TokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<MessageResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<TokenResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<MessageResponse>

    @GET("layanan")
    suspend fun getLayanan(@Query("search") search: String?): Response<List<Layanan>>

    @POST("layanan")
    suspend fun createLayanan(@Body body: LayananRequest): Response<Layanan>

    @PUT("layanan/{id}")
    suspend fun updateLayanan(@Path("id") id: Int, @Body body: LayananRequest): Response<Layanan>

    @DELETE("layanan/{id}")
    suspend fun deleteLayanan(@Path("id") id: Int): Response<MessageResponse>

    @GET("pelanggan")
    suspend fun getPelanggan(@Query("search") search: String?): Response<List<Pelanggan>>

    @POST("pelanggan")
    suspend fun createPelanggan(@Body body: PelangganRequest): Response<Pelanggan>

    @PUT("pelanggan/{id}")
    suspend fun updatePelanggan(@Path("id") id: Int, @Body body: PelangganRequest): Response<Pelanggan>

    @DELETE("pelanggan/{id}")
    suspend fun deletePelanggan(@Path("id") id: Int): Response<MessageResponse>

    @GET("hewan")
    suspend fun getHewan(@Query("search") search: String?): Response<List<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): Response<Hewan>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): Response<Hewan>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<MessageResponse>

    @GET("reservasi")
    suspend fun getReservasi(@Query("search") search: String?): Response<List<Reservasi>>

    @POST("reservasi")
    suspend fun createReservasi(@Body body: ReservasiRequest): Response<Reservasi>

    @PUT("reservasi/{id}")
    suspend fun updateReservasi(@Path("id") id: Int, @Body body: ReservasiRequest): Response<Reservasi>

    @DELETE("reservasi/{id}")
    suspend fun deleteReservasi(@Path("id") id: Int): Response<MessageResponse>

    @GET("admin/profil")
    suspend fun getProfil(): Response<Admin>

    @PUT("admin/profil")
    suspend fun updateProfil(@Body body: ProfilRequest): Response<Admin>
}