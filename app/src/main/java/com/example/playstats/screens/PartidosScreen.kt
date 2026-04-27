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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.playstats.model.Equipo
import com.example.playstats.model.Partido
import com.example.playstats.viewmodel.FutbolViewModel

@Composable
fun PartidosScreen(vm: FutbolViewModel = viewModel()) {

    val partidos   = vm.partidos.observeAsState(emptyList<Partido>()).value ?: emptyList()
    val resultados = vm.resultados.observeAsState(emptyList<List<String>>()).value ?: emptyList()
    val equipos    = vm.equipos.observeAsState(emptyList<Equipo>()).value ?: emptyList()
    val error      = vm.error.observeAsState("").value ?: ""
    val mensaje    = vm.mensaje.observeAsState("").value ?: ""

    var mostrandoResultados by remember { mutableStateOf(false) }
    var expandedFab         by remember { mutableStateOf(false) }
    var mostrarAgregar      by remember { mutableStateOf(false) }
    var mostrarEliminar     by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.cargarPartidos(); vm.cargarEquipos() }
    LaunchedEffect(mensaje) {
        if (mensaje.isNotEmpty()) { snackbarHostState.showSnackbar(mensaje); vm.mensaje.value = "" }
    }
    LaunchedEffect(error) {
        if (error.isNotEmpty()) { snackbarHostState.showSnackbar(error); vm.error.value = "" }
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
                        Icons.Default.SportsSoccer,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Partidos",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Resultados y fixtures",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            // Selector Todos / Resultados
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(Color.White, RoundedCornerShape(14.dp))
            ) {
                TabButton(
                    text = "Todos los partidos",
                    selected = !mostrandoResultados,
                    color = Color(0xFF6A1B9A),
                    modifier = Modifier.weight(1f)
                ) {
                    mostrandoResultados = false
                    vm.cargarPartidos()
                }
                TabButton(
                    text = "Resultados",
                    selected = mostrandoResultados,
                    color = Color(0xFF1565C0),
                    modifier = Modifier.weight(1f)
                ) {
                    mostrandoResultados = true
                    vm.resultadosPartidos()
                }
            }

            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }
                if (mostrandoResultados) {
                    items(resultados) { fila -> ResultadoCard(fila) }
                } else {
                    items(partidos) { partido -> PartidoCard(partido, equipos) }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        if (mostrarAgregar) {
            AgregarPartidoDialog(
                equipos = equipos,
                onDismiss = { mostrarAgregar = false },
                onGuardar = { vm.guardarPartido(it); mostrarAgregar = false }
            )
        }

        if (mostrarEliminar) {
            EliminarDialog(
                titulo = "Eliminar Partido",
                items = partidos.map { partido ->
                    val local = equipos.find { it.idEquipo == partido.equipoLocal }?.nombre ?: "Equipo ${partido.equipoLocal}"
                    val visita = equipos.find { it.idEquipo == partido.equipoVisita }?.nombre ?: "Equipo ${partido.equipoVisita}"
                    "$local vs $visita (${partido.fecha})" to (partido.idPartido ?: 0L)
                },
                onDismiss = { mostrarEliminar = false },
                onEliminar = { vm.eliminarPartido(it); mostrarEliminar = false }
            )
        }
    }
}

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.padding(4.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) color else Color.Transparent,
            contentColor = if (selected) Color.White else Color(0xFF757575)
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp)
    ) {
        Text(
            text,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun PartidoCard(partido: Partido, equipos: List<Equipo>) {
    val nombreLocal  = equipos.find { it.idEquipo == partido.equipoLocal }?.nombre ?: "Equipo ${partido.equipoLocal}"
    val nombreVisita = equipos.find { it.idEquipo == partido.equipoVisita }?.nombre ?: "Equipo ${partido.equipoVisita}"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("📅 ${partido.fecha}", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                Text("🏟️ ${partido.estadio}", fontSize = 11.sp, color = Color(0xFF9E9E9E))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    nombreLocal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFF6A1B9A), RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        "${partido.golesLocal}  -  ${partido.golesVisita}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    nombreVisita,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ResultadoCard(fila: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "📅 ${fila.getOrNull(0) ?: "?"}",
                fontSize = 11.sp,
                color = Color(0xFF9E9E9E)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    fila.getOrNull(1) ?: "?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFF1565C0), RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        "${fila.getOrNull(3) ?: "?"}  -  ${fila.getOrNull(4) ?: "?"}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    fila.getOrNull(2) ?: "?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarPartidoDialog(
    equipos: List<Equipo>,
    onDismiss: () -> Unit,
    onGuardar: (Partido) -> Unit
) {
    var fecha          by remember { mutableStateOf("") }
    var estadio        by remember { mutableStateOf("") }
    var golesLocal     by remember { mutableStateOf("") }
    var golesVisita    by remember { mutableStateOf("") }
    var localSel       by remember { mutableStateOf<Equipo?>(null) }
    var visitaSel      by remember { mutableStateOf<Equipo?>(null) }
    var expandedLocal  by remember { mutableStateOf(false) }
    var expandedVisita by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                Text(
                    "Nuevo Partido",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF6A1B9A)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Equipo local
                Text("Equipo Local", fontSize = 12.sp, color = Color(0xFF757575))
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedLocal,
                    onExpandedChange = { expandedLocal = it }
                ) {
                    OutlinedTextField(
                        value = localSel?.nombre ?: "Selecciona equipo local",
                        onValueChange = {}, readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLocal) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedLocal,
                        onDismissRequest = { expandedLocal = false }
                    ) {
                        equipos.forEach { equipo ->
                            DropdownMenuItem(
                                text = { Text(equipo.nombre) },
                                onClick = { localSel = equipo; expandedLocal = false }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Equipo visitante
                Text("Equipo Visitante", fontSize = 12.sp, color = Color(0xFF757575))
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedVisita,
                    onExpandedChange = { expandedVisita = it }
                ) {
                    OutlinedTextField(
                        value = visitaSel?.nombre ?: "Selecciona equipo visitante",
                        onValueChange = {}, readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVisita) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedVisita,
                        onDismissRequest = { expandedVisita = false }
                    ) {
                        equipos.forEach { equipo ->
                            DropdownMenuItem(
                                text = { Text(equipo.nombre) },
                                onClick = { visitaSel = equipo; expandedVisita = false }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it },
                    label = { Text("Fecha (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = estadio,
                    onValueChange = { estadio = it },
                    label = { Text("Estadio") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = golesLocal,
                        onValueChange = { golesLocal = it },
                        label = { Text("Goles Local") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = golesVisita,
                        onValueChange = { golesVisita = it },
                        label = { Text("Goles Visita") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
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
                            if (localSel != null && visitaSel != null && fecha.isNotEmpty()) {
                                onGuardar(
                                    Partido(
                                        idPartido = null,
                                        fecha = fecha,
                                        estadio = estadio,
                                        equipoLocal = localSel?.idEquipo,
                                        equipoVisita = visitaSel?.idEquipo,
                                        golesLocal = golesLocal.toIntOrNull() ?: 0,
                                        golesVisita = golesVisita.toIntOrNull() ?: 0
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