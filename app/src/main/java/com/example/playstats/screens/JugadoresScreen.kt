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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.playstats.model.Equipo
import com.example.playstats.model.Jugador
import com.example.playstats.viewmodel.FutbolViewModel
import androidx.compose.runtime.livedata.observeAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JugadoresScreen(vm: FutbolViewModel = viewModel()) {

    val jugadores    = vm.jugadores.observeAsState(emptyList<Jugador>()).value ?: emptyList()
    val equipos      = vm.equipos.observeAsState(emptyList<Equipo>()).value ?: emptyList()
    val error        = vm.error.observeAsState("").value ?: ""
    val mensaje      = vm.mensaje.observeAsState("").value ?: ""

    var expandedFab       by remember { mutableStateOf(false) }
    var mostrarAgregar    by remember { mutableStateOf(false) }
    var mostrarEliminar   by remember { mutableStateOf(false) }
    var jugadorAEliminar  by remember { mutableStateOf<Long?>(null) }
    var expandedEquipo    by remember { mutableStateOf(false) }
    var equipoSeleccionado by remember { mutableStateOf<Equipo?>(null) }
    var minGoles          by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.cargarJugadores()
        vm.cargarEquipos()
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
                colorAgregar = Color(0xFF2E7D32),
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
                            colors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32))
                        )
                    )
                    .padding(top = 48.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
            ) {
                Column {
                    Icon(Icons.Default.Person, contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Jugadores", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${jugadores.size} jugadores encontrados", fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f))
                }
            }

            // Filtros
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Filtros", fontWeight = FontWeight.Bold,
                        fontSize = 14.sp, color = Color(0xFF424242))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Filtro por equipo — dropdown
                    Text("Filtrar por equipo", fontSize = 12.sp, color = Color(0xFF757575))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExposedDropdownMenuBox(
                            expanded = expandedEquipo,
                            onExpandedChange = { expandedEquipo = it },
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            OutlinedTextField(
                                value = equipoSeleccionado?.let { "${it.nombre} (ID: ${it.idEquipo})" }
                                    ?: "Selecciona un equipo",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEquipo) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            ExposedDropdownMenu(
                                expanded = expandedEquipo,
                                onDismissRequest = { expandedEquipo = false }
                            ) {
                                equipos.forEach { equipo ->
                                    DropdownMenuItem(
                                        text = { Text("${equipo.nombre} (ID: ${equipo.idEquipo})") },
                                        onClick = {
                                            equipoSeleccionado = equipo
                                            expandedEquipo = false
                                        }
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { equipoSeleccionado?.let { vm.jugadoresPorEquipo(it.idEquipo ?: 0L) } },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                        ) { Text("Filtrar") }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Filtro por goles — manual
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = minGoles,
                            onValueChange = { minGoles = it },
                            label = { Text("Mín. goles") },
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Button(
                            onClick = { minGoles.toIntOrNull()?.let { vm.jugadoresConMasDeXGoles(it) } },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
                        ) { Text("Filtrar") }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            equipoSeleccionado = null
                            minGoles = ""
                            vm.cargarJugadores()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null,
                            modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ver Todos")
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(jugadores) { jugador -> JugadorCard(jugador) }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        // Dialog agregar jugador
        if (mostrarAgregar) {
            AgregarJugadorDialog(
                equipos = equipos,
                onDismiss = { mostrarAgregar = false },
                onGuardar = { vm.guardarJugador(it); mostrarAgregar = false }
            )
        }

        // Dialog eliminar jugador
        if (mostrarEliminar) {
            EliminarDialog(
                titulo = "Eliminar Jugador",
                items = jugadores.map { "${it.nombre} (#${it.dorsal})" to (it.idJugador ?: 0L) },
                onDismiss = { mostrarEliminar = false },
                onEliminar = { vm.eliminarJugador(it); mostrarEliminar = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarJugadorDialog(
    equipos: List<Equipo>,
    onDismiss: () -> Unit,
    onGuardar: (Jugador) -> Unit
) {
    var nombre          by remember { mutableStateOf("") }
    var posicion        by remember { mutableStateOf("") }
    var dorsal          by remember { mutableStateOf("") }
    var fechaNac        by remember { mutableStateOf("") }
    var nacionalidad    by remember { mutableStateOf("") }
    var equipoSel       by remember { mutableStateOf<Equipo?>(null) }
    var expandedEquipo  by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                Text("Nuevo Jugador", fontWeight = FontWeight.Bold,
                    fontSize = 18.sp, color = Color(0xFF1B5E20))
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre completo") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(value = posicion, onValueChange = { posicion = it },
                    label = { Text("Posición") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dorsal, onValueChange = { dorsal = it },
                        label = { Text("Dorsal") }, modifier = Modifier.weight(1f),
                        singleLine = true, shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = nacionalidad, onValueChange = { nacionalidad = it },
                        label = { Text("Nacionalidad") }, modifier = Modifier.weight(1f),
                        singleLine = true, shape = RoundedCornerShape(12.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(value = fechaNac, onValueChange = { fechaNac = it },
                    label = { Text("Fecha nac. (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(expanded = expandedEquipo,
                    onExpandedChange = { expandedEquipo = it }) {
                    OutlinedTextField(
                        value = equipoSel?.nombre ?: "Selecciona equipo",
                        onValueChange = {}, readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEquipo) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp))
                    ExposedDropdownMenu(expanded = expandedEquipo,
                        onDismissRequest = { expandedEquipo = false }) {
                        equipos.forEach { equipo ->
                            DropdownMenuItem(
                                text = { Text(equipo.nombre) },
                                onClick = { equipoSel = equipo; expandedEquipo = false })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)) { Text("Cancelar") }
                    Button(
                        onClick = {
                            if (nombre.isNotEmpty() && equipoSel != null) {
                                onGuardar(Jugador(
                                    idJugador = null,
                                    nombre = nombre,
                                    posicion = posicion,
                                    dorsal = dorsal.toIntOrNull() ?: 0,
                                    fechaNac = fechaNac,
                                    nacionalidad = nacionalidad,
                                    equipo = equipoSel
                                ))
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

@Composable
fun JugadorCard(jugador: Jugador) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp)
                .background(Color(0xFF2E7D32), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center) {
                Text("#${jugador.dorsal}", color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(jugador.nombre, fontWeight = FontWeight.Bold,
                    fontSize = 15.sp, color = Color(0xFF212121))
                Spacer(modifier = Modifier.height(2.dp))
                Row {
                    ChipLabel(jugador.posicion, Color(0xFF1B5E20))
                    Spacer(modifier = Modifier.width(6.dp))
                    ChipLabel(jugador.nacionalidad, Color(0xFF1565C0))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(jugador.equipo?.nombre ?: "Sin equipo",
                    fontSize = 12.sp, color = Color(0xFF757575))
            }
        }
    }
}

@Composable
fun ChipLabel(text: String, color: Color) {
    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp))
        .background(color.copy(alpha = 0.1f))
        .padding(horizontal = 8.dp, vertical = 2.dp)) {
        Text(text, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium)
    }
}