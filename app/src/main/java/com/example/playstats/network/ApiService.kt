package com.example.playstats.network

import com.example.playstats.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── JUGADORES ──────────────────────────────────────────
    @GET("jugadores")
    suspend fun listarJugadores(): Response<List<Jugador>>

    @POST("jugadores")
    suspend fun guardarJugador(@Body jugador: Jugador): Response<Jugador>

    @GET("jugadores/{id}")
    suspend fun obtenerJugador(@Path("id") id: Long): Response<Jugador>

    @DELETE("jugadores/{id}")
    suspend fun eliminarJugador(@Path("id") id: Long): Response<Void>

    @GET("jugadores/equipo/{id}")
    suspend fun jugadoresPorEquipo(@Path("id") id: Long): Response<List<Jugador>>

    @GET("jugadores/goles/{x}")
    suspend fun jugadoresConMasDeXGoles(@Path("x") x: Int): Response<List<Jugador>>

    // ── EQUIPOS ────────────────────────────────────────────
    @GET("equipos")
    suspend fun listarEquipos(): Response<List<Equipo>>

    @POST("equipos")
    suspend fun guardarEquipo(@Body equipo: Equipo): Response<Equipo>

    @DELETE("equipos/{id}")
    suspend fun eliminarEquipo(@Path("id") id: Long): Response<Void>

    // ── ENTRENADORES ───────────────────────────────────────
    @GET("entrenadores")
    suspend fun listarEntrenadores(): Response<List<Entrenador>>

    @POST("entrenadores")
    suspend fun guardarEntrenador(@Body entrenador: Entrenador): Response<Entrenador>

    @DELETE("entrenadores/{id}")
    suspend fun eliminarEntrenador(@Path("id") id: Long): Response<Void>

    // ── PARTIDOS ───────────────────────────────────────────
    @GET("partidos")
    suspend fun listarPartidos(): Response<List<Partido>>

    @POST("partidos")
    suspend fun guardarPartido(@Body partido: Partido): Response<Partido>

    @DELETE("partidos/{id}")
    suspend fun eliminarPartido(@Path("id") id: Long): Response<Void>

    @GET("partidos/goles/{idEquipo}")
    suspend fun totalGolesEquipo(@Path("idEquipo") id: Long): Response<Int>

    @GET("partidos/resultados")
    suspend fun resultadosPartidos(): Response<List<List<String>>>

    // ── ESTADÍSTICAS ───────────────────────────────────────
    @GET("estadisticas")
    suspend fun listarEstadisticas(): Response<List<EstadisticaJugador>>

    @POST("estadisticas")
    suspend fun guardarEstadistica(@Body est: EstadisticaJugador): Response<EstadisticaJugador>

    @GET("estadisticas/{id}")
    suspend fun obtenerEstadistica(@Path("id") id: Long): Response<EstadisticaJugador>

    @DELETE("estadisticas/{id}")
    suspend fun eliminarEstadistica(@Path("id") id: Long): Response<Void>
}