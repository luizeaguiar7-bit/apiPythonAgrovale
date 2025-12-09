package com.example.meuaplicativo

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("/api/v1/machines")
    suspend fun getMachines(): Response<List<Machine>>

    @POST("/api/v1/machines")
    suspend fun registerMachine(@Body machine: Machine): Response<Machine>
}
