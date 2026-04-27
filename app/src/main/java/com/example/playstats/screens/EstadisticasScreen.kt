package com.example.playstats.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.playstats.model.EstadisticaJugador
import com.example.playstats.model.Jugador
import com.example.playstats.model.Partido
import com.example.playstats.viewmodel.FutbolViewModel

@Composable
fun EstadisticasScreen(vm: FutbolViewModel = viewModel()) {

    val estadisticas = vm.estadisticas.observeAsState(emptyList<EstadisticaJugador>()).value ?: emptyList()
    val jugadores    = vm.jugadores.observeAsState(emptyList<Jugador>()).value ?: emptyList()
    val partidos     = vm.partidos.observeAsState(emptyList<Partido>()).value ?: emptyList()
    val error        = vm.error.observeAsState("").value ?: ""
    val mensaje      = vm.mensaje.observeAsState("").value ?: ""

    var expandedFab     by remember { mutableStateOf(false) }
    var mostrarAgregar  by remember { mutableStateOf(false) }
    var mostrarEliminar by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.cargarEstadisticas()
        vm.cargarJugadores()
        vm.cargarPartidos()
    }

    LaunchedEffect(mensaje) {
        if (mensaje.isNotEmpty()) {
            snackbarHostState.showSnackbar(mensaje)
            vm.mensaje.value = ""
        }
    }

    LaunchedEffect(error) {
        if (error.isNotEmpty()) {
            snackbarHostState.showSnackbar(error)
            vm.error.value = ""
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            SpeedDialFab(
                expanded = expandedFab,
                onToggle = { expandedFab = !expandedFab },
                onAgregar = { mostrarAgregar = true },
                onEliminar = { mostrarEliminar = true },
                colorAgregar = Color(0xFF6A1B9A),
                colorEliminar = Color(0xFFC62828)
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(padding)
        ) {

            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF4A148C), Color(0xFF6A1B9A))
                        )
                    )
                    .padding(top = 48.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
            ) {
                Column {
                    Icon(
                        Icons.Default.BarChart,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Estadísticas",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "${estadisticas.size} registros encontrados",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estadisticas) { est ->
                    EstadisticaCard(est)
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        if (mostrarAgregar) {
            AgregarEstadisticaDialog(
                jugadores = jugadores,
                partidos = partidos,
                onDismiss = { mostrarAgregar = false },
                onGuardar = { vm.guardarEstadistica(it); mostrarAgregar = false }
            )
        }

        if (mostrarEliminar) {
            EliminarDialog(
                titulo = "Eliminar Estadística",
                items = estadisticas.map {
                    "${it.jugador?.nombre ?: "Jugador"} — Partido ID: ${it.partido?.idPartido ?: "?"}" to (it.idEstadistica ?: 0L)
                },
                onDismiss = { mostrarEliminar = false },
                onEliminar = { vm.eliminarEstadistica(it); mostrarEliminar = false }
            )
        }
    }
}

@Composable
fun EstadisticaCard(estadistica: EstadisticaJugador) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        estadistica.jugador?.nombre ?: "Jugador desconocido",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF212121)
                    )
                    Text(
                        "Partido ID: ${estadistica.partido?.idPartido ?: "?"}",
                        fontSize = 12.sp,
                        color = Color(0xFF9E9E9E)
                    )
                    Text(
                        "Fecha: ${estadistica.partido?.fecha ?: "?"}",
                        fontSize = 11.sp,
                        color = Color(0xFF9E9E9E)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFF0F0F0))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatChip("⏱️", "${estadistica.minutosJugados}", "min")
                StatChip("⚽", "${estadistica.goles}", "goles")
                StatChip("🎯", "${estadistica.asistencias}", "asist.")
                StatChip("🟨", "${estadistica.tarjetasAmarillas}", "amarillas")
                StatChip("🟥", "${estadistica.tarjetasRojas}", "rojas")
            }
        }
    }
}

@Composable
fun StatChip(emoji: String, valor: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 16.sp)
        Text(valor, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF212121))
        Text(label, fontSize = 10.sp, color = Color(0xFF9E9E9E))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarEstadisticaDialog(
    jugadores: List<Jugador>,
    partidos: List<Partido>,
    onDismiss: () -> Unit,
    onGuardar: (EstadisticaJugador) -> Unit
) {
    var jugadorSeleccionado by remember { mutableStateOf<Jugador?>(null) }
    var partidoSeleccionado by remember { mutableStateOf<Partido?>(null) }
    var minutos             by remember { mutableStateOf("") }
    var goles               by remember { mutableStateOf("") }
    var asistencias         by remember { mutableStateOf("") }
    var tarjetasAmarillas   by remember { mutableStateOf("") }
    var tarjetasRojas       by remember { mutableStateOf("") }
    var expandedJugador     by remember { mutableStateOf(false) }
    var expandedPartido     by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    "Nueva Estadística",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF4A148C)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Selector jugador
                Text("Jugador", fontSize = 12.sp, color = Color(0xFF757575))
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedJugador,
                    onExpandedChange = { expandedJugador = it }
                ) {
                    OutlinedTextField(
                        value = jugadorSeleccionado?.let { "#${it.dorsal} ${it.nombre}" }
                            ?: "Selecciona un jugador",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedJugador) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedJugador,
                        onDismissRequest = { expandedJugador = false }
                    ) {
                        jugadores.forEach { jugador ->
                            DropdownMenuItem(
                                text = { Text("#${jugador.dorsal} ${jugador.nombre}") },
                                onClick = {
                                    jugadorSeleccionado = jugador
                                    expandedJugador = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selector partido
                Text("Partido", fontSize = 12.sp, color = Color(0xFF757575))
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedPartido,
                    onExpandedChange = { expandedPartido = it }
                ) {
                    OutlinedTextField(
                        value = partidoSeleccionado?.let {
                            "Partido ID: ${it.idPartido} (${it.fecha})"
                        } ?: "Selecciona un partido",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPartido) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedPartido,
                        onDismissRequest = { expandedPartido = false }
                    ) {
                        partidos.forEach { partido ->
                            DropdownMenuItem(
                                text = { Text("ID: ${partido.idPartido} — ${partido.fecha} | ${partido.estadio}") },
                                onClick = {
                                    partidoSeleccionado = partido
                                    expandedPartido = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Campos numéricos
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoNumerico("Minutos", minutos, Modifier.weight(1f)) { minutos = it }
                    CampoNumerico("Goles", goles, Modifier.weight(1f)) { goles = it }
                    CampoNumerico("Asist.", asistencias, Modifier.weight(1f)) { asistencias = it }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoNumerico("🟨 Amarillas", tarjetasAmarillas, Modifier.weight(1f)) { tarjetasAmarillas = it }
                    CampoNumerico("🟥 Rojas", tarjetasRojas, Modifier.weight(1f)) { tarjetasRojas = it }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancelar") }

                    Button(
                        onClick = {
                            if (jugadorSeleccionado != null && partidoSeleccionado != null) {
                                onGuardar(
                                    EstadisticaJugador(
                                        idEstadistica = null,
                                        jugador = jugadorSeleccionado,
                                        partido = partidoSeleccionado,
                                        minutosJugados = minutos.toIntOrNull() ?: 0,
                                        goles = goles.toIntOrNull() ?: 0,
                                        asistencias = asistencias.toIntOrNull() ?: 0,
                                        tarjetasAmarillas = tarjetasAmarillas.toIntOrNull() ?: 0,
                                        tarjetasRojas = tarjetasRojas.toIntOrNull() ?: 0
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

@Composable
fun CampoNumerico(
    label: String,
    value: String,
    modifier: Modifier,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp)
    )
}