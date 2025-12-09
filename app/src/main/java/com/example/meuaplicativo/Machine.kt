package com.example.meuaplicativo

import com.google.gson.annotations.SerializedName

data class Machine(
    val id: Int,
    @SerializedName("nome") val machineName: String,
    @SerializedName("codigo_identificacao") val identificationCode: String,
    val setor: String,
    val status: String,
    @SerializedName("data_aquisicao") val acquisitionDate: String,
    @SerializedName("user_id") val userId: Int,
    val plantio: Boolean
)
