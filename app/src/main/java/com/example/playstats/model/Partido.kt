package com.example.playstats.model

import com.google.gson.annotations.SerializedName

data class Partido(
    @SerializedName("idPartido")    val idPartido: Long? = null,
    @SerializedName("fecha")        val fecha: String,
    @SerializedName("estadio")      val estadio: String,
    @SerializedName("equipoLocal")  val equipoLocal: Long? = null,
    @SerializedName("equipoVisita") val equipoVisita: Long? = null,
    @SerializedName("golesLocal")   val golesLocal: Int,
    @SerializedName("golesVisita")  val golesVisita: Int
)