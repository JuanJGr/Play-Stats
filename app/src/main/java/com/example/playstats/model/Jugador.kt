package com.example.playstats.model

import com.google.gson.annotations.SerializedName

data class Jugador(
    @SerializedName("idJugador")    val idJugador: Long? = null,
    @SerializedName("nombre")       val nombre: String,
    @SerializedName("posicion")     val posicion: String,
    @SerializedName("dorsal")       val dorsal: Int,
    @SerializedName("fechaNac")     val fechaNac: String? = null,
    @SerializedName("nacionalidad") val nacionalidad: String,
    @SerializedName("equipo")       val equipo: Equipo? = null
)