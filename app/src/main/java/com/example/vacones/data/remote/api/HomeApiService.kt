package com.example.vacones.data.remote.api

import com.example.vacones.data.remote.dto.DashboardDto
import com.example.vacones.data.remote.dto.RanchDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

/** Data required by the ranch dashboard. */
interface HomeApiService {
    @GET("api/ranches")
    suspend fun ranches(@Header("Authorization") authorization: String): List<RanchDto>

    @GET("api/ranches/{ranchId}/dashboard")
    suspend fun dashboard(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String
    ): DashboardDto
}
