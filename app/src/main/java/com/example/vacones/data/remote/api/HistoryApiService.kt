package com.example.vacones.data.remote.api

import com.example.vacones.data.remote.dto.HistoryAnalysisDto
import com.example.vacones.data.remote.dto.HistoryCowDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

interface HistoryApiService {
    @GET("api/ranches/{ranchId}/cows")
    suspend fun cows(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String
    ): List<HistoryCowDto>

    @GET("api/ranches/{ranchId}/cows/{cowId}/analyses")
    suspend fun analyses(
        @Header("Authorization") authorization: String,
        @Path("ranchId") ranchId: String,
        @Path("cowId") cowId: String
    ): List<HistoryAnalysisDto>
}
