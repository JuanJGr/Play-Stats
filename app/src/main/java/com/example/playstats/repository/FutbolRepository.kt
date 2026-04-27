package com.example.playstats.repository

import com.example.playstats.model.*
import com.example.playstats.network.RetrofitClient

class FutbolRepository {
    private val api = RetrofitClient.instance

    suspend fun listarJugadores()                         = api.listarJugadores()
    suspend fun guardarJugador(j: Jugador)                = api.guardarJugador(j)
    suspend fun eliminarJugador(id: Long)                 = api.eliminarJugador(id)
    suspend fun jugadoresPorEquipo(id: Long)              = api.jugadoresPorEquipo(id)
    suspend fun jugadoresConMasDeXGoles(x: Int)           = api.jugadoresConMasDeXGoles(x)

    suspend fun listarEquipos()                           = api.listarEquipos()
    suspend fun guardarEquipo(e: Equipo)                  = api.guardarEquipo(e)
    suspend fun eliminarEquipo(id: Long)                  = api.eliminarEquipo(id)

    suspend fun listarEntrenadores()                      = api.listarEntrenadores()
    suspend fun guardarEntrenador(e: Entrenador)          = api.guardarEntrenador(e)
    suspend fun eliminarEntrenador(id: Long)              = api.eliminarEntrenador(id)

    suspend fun listarPartidos()                          = api.listarPartidos()
    suspend fun guardarPartido(p: Partido)                = api.guardarPartido(p)
    suspend fun eliminarPartido(id: Long)                 = api.eliminarPartido(id)
    suspend fun totalGolesEquipo(id: Long)                = api.totalGolesEquipo(id)
    suspend fun resultadosPartidos()                      = api.resultadosPartidos()

    suspend fun listarEstadisticas()                      = api.listarEstadisticas()
    suspend fun guardarEstadistica(e: EstadisticaJugador) = api.guardarEstadistica(e)
    suspend fun eliminarEstadistica(id: Long)             = api.eliminarEstadistica(id)
}