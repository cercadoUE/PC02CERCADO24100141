package com.example.pc02cercado24100141.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class ExchangeRateResponse(
    val result: String,
    val conversion_rates: Map<String, Double>
)

interface ExchangeRateService {
    @GET("v6/{apiKey}/latest/USD")
    suspend fun getRates(@Path("apiKey") apiKey: String): ExchangeRateResponse
}

object ExchangeRateClient {
    private const val BASE_URL = "https://v6.exchangerate-api.com/"

    val service: ExchangeRateService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExchangeRateService::class.java)
    }
}
