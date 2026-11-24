package com.example.vacones.data.remote.api

/** Builds the configured HTTP client once for the current app process. */
object AuthApiClient {
    val service: AuthApiService by lazy { VaconesApiClient.create(AuthApiService::class.java) }
}
