package com.example.playstats.model

import com.google.gson.annotations.SerializedName

data class EstadisticaJugador(
    @SerializedName("idEstadistica")      val idEstadistica: Long? = null,
    @SerializedName("jugador")            val jugador: Jugador? = null,
    @SerializedName("partido")            val partido: Partido? = null,
    @SerializedName("minutosJugados")     val minutosJugados: Int,
    @SerializedName("goles")              val goles: Int,
    @SerializedName("asistencias")        val asistencias: Int,
    @SerializedName("tarjetasAmarillas")  val tarjetasAmarillas: Int,
    @SerializedName("tarjetasRojas")      val tarjetasRojas: Int
)