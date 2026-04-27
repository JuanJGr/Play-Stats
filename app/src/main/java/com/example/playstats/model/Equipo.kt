package com.example.playstats.model

import com.google.gson.annotations.SerializedName

data class Equipo(
    @SerializedName("idEquipo")   val idEquipo: Long? = null,
    @SerializedName("nombre")     val nombre: String,
    @SerializedName("ciudad")     val ciudad: String,
    @SerializedName("fundacion")  val fundacion: String? = null
)