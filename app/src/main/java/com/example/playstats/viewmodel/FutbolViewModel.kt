package com.example.playstats.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playstats.model.*
import com.example.playstats.repository.FutbolRepository
import kotlinx.coroutines.launch

class FutbolViewModel : ViewModel() {

    private val repo = FutbolRepository()

    val jugadores    = MutableLiveData<List<Jugador>>(emptyList())
    val equipos      = MutableLiveData<List<Equipo>>(emptyList())
    val entrenadores = MutableLiveData<List<Entrenador>>(emptyList())
    val partidos     = MutableLiveData<List<Partido>>(emptyList())
    val estadisticas = MutableLiveData<List<EstadisticaJugador>>(emptyList())
    val totalGoles   = MutableLiveData<Int?>()
    val resultados   = MutableLiveData<List<List<String>>>(emptyList())
    val error        = MutableLiveData<String>("")
    val mensaje      = MutableLiveData<String>("")

    // ── JUGADORES ──────────────────────────────────────────
    fun cargarJugadores() = viewModelScope.launch {
        try {
            val r = repo.listarJugadores()
            if (r.isSuccessful) jugadores.value = r.body() ?: emptyList()
            else error.value = "Error al cargar jugadores: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun guardarJugador(j: Jugador) = viewModelScope.launch {
        try {
            val r = repo.guardarJugador(j)
            if (r.isSuccessful) { mensaje.value = "Jugador guardado"; cargarJugadores() }
            else error.value = "Error al guardar jugador: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun eliminarJugador(id: Long) = viewModelScope.launch {
        try {
            val r = repo.eliminarJugador(id)
            if (r.isSuccessful) { mensaje.value = "Jugador eliminado"; cargarJugadores() }
            else error.value = "Error al eliminar jugador: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun jugadoresPorEquipo(id: Long) = viewModelScope.launch {
        try {
            val r = repo.jugadoresPorEquipo(id)
            if (r.isSuccessful) jugadores.value = r.body() ?: emptyList()
            else error.value = "Error filtro equipo: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun jugadoresConMasDeXGoles(x: Int) = viewModelScope.launch {
        try {
            val r = repo.jugadoresConMasDeXGoles(x)
            if (r.isSuccessful) jugadores.value = r.body() ?: emptyList()
            else error.value = "Error filtro goles: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    // ── EQUIPOS ────────────────────────────────────────────
    fun cargarEquipos() = viewModelScope.launch {
        try {
            val r = repo.listarEquipos()
            if (r.isSuccessful) equipos.value = r.body() ?: emptyList()
            else error.value = "Error al cargar equipos: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun guardarEquipo(e: Equipo) = viewModelScope.launch {
        try {
            val r = repo.guardarEquipo(e)
            if (r.isSuccessful) { mensaje.value = "Equipo guardado"; cargarEquipos() }
            else error.value = "Error al guardar equipo: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun eliminarEquipo(id: Long) = viewModelScope.launch {
        try {
            val r = repo.eliminarEquipo(id)
            if (r.isSuccessful) { mensaje.value = "Equipo eliminado"; cargarEquipos() }
            else error.value = "Error al eliminar equipo: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun totalGolesEquipo(id: Long) = viewModelScope.launch {
        try {
            val r = repo.totalGolesEquipo(id)
            if (r.isSuccessful) totalGoles.value = r.body()
            else error.value = "Error goles equipo: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    // ── ENTRENADORES ───────────────────────────────────────
    fun cargarEntrenadores() = viewModelScope.launch {
        try {
            val r = repo.listarEntrenadores()
            if (r.isSuccessful) entrenadores.value = r.body() ?: emptyList()
            else error.value = "Error al cargar entrenadores: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun guardarEntrenador(e: Entrenador) = viewModelScope.launch {
        try {
            val r = repo.guardarEntrenador(e)
            if (r.isSuccessful) { mensaje.value = "Entrenador guardado"; cargarEntrenadores() }
            else error.value = "Error al guardar entrenador: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun eliminarEntrenador(id: Long) = viewModelScope.launch {
        try {
            val r = repo.eliminarEntrenador(id)
            if (r.isSuccessful) { mensaje.value = "Entrenador eliminado"; cargarEntrenadores() }
            else error.value = "Error al eliminar entrenador: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    // ── PARTIDOS ───────────────────────────────────────────
    fun cargarPartidos() = viewModelScope.launch {
        try {
            val r = repo.listarPartidos()
            if (r.isSuccessful) partidos.value = r.body() ?: emptyList()
            else error.value = "Error al cargar partidos: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun guardarPartido(p: Partido) = viewModelScope.launch {
        try {
            val r = repo.guardarPartido(p)
            if (r.isSuccessful) { mensaje.value = "Partido guardado"; cargarPartidos() }
            else error.value = "Error al guardar partido: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun eliminarPartido(id: Long) = viewModelScope.launch {
        try {
            val r = repo.eliminarPartido(id)
            if (r.isSuccessful) { mensaje.value = "Partido eliminado"; cargarPartidos() }
            else error.value = "Error al eliminar partido: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun resultadosPartidos() = viewModelScope.launch {
        try {
            val r = repo.resultadosPartidos()
            if (r.isSuccessful) resultados.value = r.body() ?: emptyList()
            else error.value = "Error resultados: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    // ── ESTADÍSTICAS ───────────────────────────────────────
    fun cargarEstadisticas() = viewModelScope.launch {
        try {
            val r = repo.listarEstadisticas()
            if (r.isSuccessful) estadisticas.value = r.body() ?: emptyList()
            else error.value = "Error al cargar estadísticas: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun guardarEstadistica(est: EstadisticaJugador) = viewModelScope.launch {
        try {
            val r = repo.guardarEstadistica(est)
            if (r.isSuccessful) { mensaje.value = "Estadística guardada"; cargarEstadisticas() }
            else error.value = "Error al guardar estadística: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }

    fun eliminarEstadistica(id: Long) = viewModelScope.launch {
        try {
            val r = repo.eliminarEstadistica(id)
            if (r.isSuccessful) { mensaje.value = "Estadística eliminada"; cargarEstadisticas() }
            else error.value = "Error al eliminar estadística: ${r.code()}"
        } catch (e: Exception) { error.value = "Sin conexión: ${e.message}" }
    }
}