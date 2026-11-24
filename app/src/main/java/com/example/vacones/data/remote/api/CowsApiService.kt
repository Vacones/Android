package com.example.vacones.data.remote.api

import com.example.vacones.data.remote.dto.CorralDto
import com.example.vacones.data.remote.dto.CowAssessmentDto
import com.example.vacones.data.remote.dto.CowDto
import com.example.vacones.data.remote.dto.CreateCowRequest
import com.example.vacones.data.remote.dto.LactationDto
import com.example.vacones.data.remote.dto.RanchDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming
import retrofit2.Response
import okhttp3.ResponseBody
import com.google.gson.JsonObject

interface CowsApiService {
    @Streaming
    @GET("api/ranches/{ranchId}/cows/{cowId}/photo")
    suspend fun photo(@Header("Authorization") token: String,
        @Path("ranchId") ranchId: String,
        @Path("cowId") cowId: String): Response<ResponseBody>

    @GET("api/ranches")
    suspend fun ranches(@Header("Authorization") token: String): List<RanchDto>

    @GET("api/ranches/{ranchId}/cows")
    suspend fun cows(@Header("Authorization") token: String, @Path("ranchId") ranchId: String,
        @Query("status") status: String): List<CowDto>

    @GET("api/ranches/{ranchId}/corrals")
    suspend fun corrals(@Header("Authorization") token: String,
        @Path("ranchId") ranchId: String): List<CorralDto>

    @GET("api/ranches/{ranchId}/cows/{cowId}/assessments")
    suspend fun assessments(@Header("Authorization") token: String,
        @Path("ranchId") ranchId: String, @Path("cowId") cowId: String): List<CowAssessmentDto>

    @GET("api/ranches/{ranchId}/cows/{cowId}/lactations")
    suspend fun lactations(@Header("Authorization") token: String,
        @Path("ranchId") ranchId: String, @Path("cowId") cowId: String): List<LactationDto>

    @POST("api/ranches/{ranchId}/cows")
    suspend fun createCow(@Header("Authorization") token: String,
        @Path("ranchId") ranchId: String, @Body body: CreateCowRequest): CowDto

    @PATCH("api/ranches/{ranchId}/cows/{cowId}")
    suspend fun updateCow(@Header("Authorization") token: String,
        @Path("ranchId") ranchId: String, @Path("cowId") cowId: String,
        @Body body: JsonObject): CowDto
}
