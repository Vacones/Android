package com.example.vacones.data.remote.api

import com.example.vacones.data.remote.dto.AnalysisDto
import com.example.vacones.data.remote.dto.AssessmentDto
import com.example.vacones.data.remote.dto.ConfirmAnalysisRequest
import com.example.vacones.data.remote.dto.CowDto
import com.example.vacones.data.remote.dto.CreateAnalysisRequest
import com.example.vacones.data.remote.dto.CreateCowRequest
import com.example.vacones.data.remote.dto.CorralDto
import com.example.vacones.data.remote.dto.LactationDto
import com.example.vacones.data.remote.dto.PredictAnalysisResponse
import com.example.vacones.data.remote.dto.RanchDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface AnalysisApiService {
    @GET("api/ranches")
    suspend fun ranches(@Header("Authorization") bearer: String): List<RanchDto>

    @GET("api/ranches/{ranchId}/cows")
    suspend fun cows(
        @Header("Authorization") bearer: String,
        @Path("ranchId") ranchId: String,
        @Query("status") status: String = "active"
    ): List<CowDto>

    @GET("api/ranches/{ranchId}/corrals")
    suspend fun corrals(
        @Header("Authorization") bearer: String,
        @Path("ranchId") ranchId: String
    ): List<CorralDto>

    @GET("api/ranches/{ranchId}/cows/{cowId}/lactations")
    suspend fun lactations(
        @Header("Authorization") bearer: String,
        @Path("ranchId") ranchId: String,
        @Path("cowId") cowId: String
    ): List<LactationDto>

    @POST("api/ranches/{ranchId}/cows")
    suspend fun createCow(
        @Header("Authorization") bearer: String,
        @Path("ranchId") ranchId: String,
        @Body body: CreateCowRequest
    ): CowDto

    @POST("api/ranches/{ranchId}/cows/{cowId}/analyses")
    suspend fun create(
        @Header("Authorization") bearer: String,
        @Path("ranchId") ranchId: String,
        @Path("cowId") cowId: String,
        @Body request: CreateAnalysisRequest
    ): AnalysisDto

    @Multipart
    @POST("api/ranches/{ranchId}/analyses/{analysisId}/photos")
    suspend fun upload(
        @Header("Authorization") bearer: String,
        @Path("ranchId") ranchId: String,
        @Path("analysisId") analysisId: String,
        @Part photos: List<MultipartBody.Part>
    )

    @POST("api/ranches/{ranchId}/analyses/{analysisId}/predict")
    suspend fun predict(
        @Header("Authorization") bearer: String,
        @Path("ranchId") ranchId: String,
        @Path("analysisId") analysisId: String
    ): PredictAnalysisResponse

    @POST("api/ranches/{ranchId}/analyses/{analysisId}/confirm")
    suspend fun confirm(
        @Header("Authorization") bearer: String,
        @Path("ranchId") ranchId: String,
        @Path("analysisId") analysisId: String,
        @Body body: ConfirmAnalysisRequest
    ): AssessmentDto
}
