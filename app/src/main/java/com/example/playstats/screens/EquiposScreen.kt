package com.example.playstats.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.playstats.model.Equipo
import com.example.playstats.viewmodel.FutbolViewModel
import androidx.compose.runtime.livedata.observeAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquiposScreen(vm: FutbolViewModel = viewModel()) {

    val equipos    = vm.equipos.observeAsState(emptyList<Equipo>()).value ?: emptyList()
    val totalGoles = vm.totalGoles.observeAsState(null).value
    val error      = vm.error.observeAsState("").value ?: ""
    val mensaje    = vm.mensaje.observeAsState("").value ?: ""

    var expandedFab      by remember { mutableStateOf(false) }
    var mostrarAgregar   by remember { mutableStateOf(false) }
    var mostrarEliminar  by remember { mutableStateOf(false) }
    var expandedEquipo   by remember { mutableStateOf(false) }
    var equipoSeleccionado by remember { mutableStateOf<Equipo?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.cargarEquipos() }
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
                colorAgregar = Color(0xFF1565C0),
                colorEliminar = Color(0xFFC62828)
            )
        }
    ) { padding ->

        Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).padding(padding)) {

            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(
                        colors = listOf(Color(0xFF0D47A1), Color(0xFF1565C0))))
                    .padding(top = 48.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
            ) {
                Column {
                    Icon(Icons.Default.Groups, contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Equipos", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${equipos.size} equipos registrados", fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f))
                }
            }

            // Buscar goles por equipo con dropdown
            Card(modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, contentDescription = null,
                            tint = Color(0xFF1565C0), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buscar equipo por ID", fontWeight = FontWeight.Bold,
                            fontSize = 14.sp, color = Color(0xFF424242))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Selecciona el equipo para ver el total de goles",
                        fontSize = 12.sp, color = Color(0xFF9E9E9E))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExposedDropdownMenuBox(
                            expanded = expandedEquipo,
                            onExpandedChange = { expandedEquipo = it },
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            OutlinedTextField(
                                value = equipoSeleccionado?.let { "${it.nombre} (ID: ${it.idEquipo})" }
                                    ?: "Selecciona un equipo",
                                onValueChange = {}, readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEquipo) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp), singleLine = true)
                            ExposedDropdownMenu(expanded = expandedEquipo,
                                onDismissRequest = { expandedEquipo = false }) {
                                equipos.forEach { equipo ->
                                    DropdownMenuItem(
                                        text = { Text("${equipo.nombre} (ID: ${equipo.idEquipo})") },
                                        onClick = { equipoSeleccionado = equipo; expandedEquipo = false })
                                }
                            }
                        }
                        Button(
                            onClick = { equipoSeleccionado?.let { vm.totalGolesEquipo(it.idEquipo ?: 0L) } },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null,
                                modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Buscar")
                        }
                    }

                    totalGoles?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp))
                            .padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SportsSoccer, contentDescription = null,
                                    tint = Color(0xFFE65100), modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("${equipoSeleccionado?.nombre ?: "Equipo"}",
                                        fontSize = 12.sp, color = Color(0xFF757575))
                                    Text("$it goles en total", fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(equipos) { equipo -> EquipoCard(equipo) }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        if (mostrarAgregar) {
            AgregarEquipoDialog(
                onDismiss = { mostrarAgregar = false },
                onGuardar = { vm.guardarEquipo(it); mostrarAgregar = false }
            )
        }

        if (mostrarEliminar) {
            EliminarDialog(
                titulo = "Eliminar Equipo",
                items = equipos.map { "${it.nombre} — ${it.ciudad}" to (it.idEquipo ?: 0L)  },
                onDismiss = { mostrarEliminar = false },
                onEliminar = { vm.eliminarEquipo(it); mostrarEliminar = false }
            )
        }
    }
}

@Composable
fun AgregarEquipoDialog(onDismiss: () -> Unit, onGuardar: (Equipo) -> Unit) {
    var nombre    by remember { mutableStateOf("") }
    var ciudad    by remember { mutableStateOf("") }
    var fundacion by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                Text(
                    "Nuevo Equipo",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF1565C0)
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del equipo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = ciudad,
                    onValueChange = { ciudad = it },
                    label = { Text("Ciudad") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = fundacion,
                    onValueChange = { fundacion = it },
                    label = { Text("Fecha de fundación (YYYY-MM-DD)") },
                    placeholder = { Text("Ej: 1920-03-15") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancelar") }

                    Button(
                        onClick = {
                            if (nombre.isNotEmpty() && ciudad.isNotEmpty() && fundacion.isNotEmpty()) {
                                onGuardar(
                                    Equipo(
                                        idEquipo = null,
                                        nombre = nombre,
                                        ciudad = ciudad,
                                        fundacion = fundacion
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

@Composable
fun EquipoCard(equipo: Equipo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(52.dp)
                    .background(Color(0xFF1565C0), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Groups,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    equipo.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF212121)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    "📍 ${equipo.ciudad}",
                    fontSize = 13.sp,
                    color = Color(0xFF616161)
                )

                Text(
                    "🏛 Fundación: ${equipo.fundacion}",
                    fontSize = 13.sp,
                    color = Color(0xFF616161)
                )
            }

            Text(
                "ID: ${equipo.idEquipo}",
                fontSize = 11.sp,
                color = Color(0xFF9E9E9E),
                modifier = Modifier.align(Alignment.Top)
            )
        }
    }
}