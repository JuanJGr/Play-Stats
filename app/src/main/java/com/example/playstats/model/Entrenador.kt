package com.example.playstats.model

import com.google.gson.annotations.SerializedName

data class Entrenador(
    @SerializedName("idEntrenador")  val idEntrenador: Long? = null,
    @SerializedName("nombre")        val nombre: String,
    @SerializedName("especialidad")  val especialidad: String,
    @SerializedName("equipo")        val equipo: Equipo? = null
)