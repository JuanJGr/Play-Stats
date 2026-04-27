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
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.playstats.model.Entrenador
import com.example.playstats.model.Equipo
import com.example.playstats.viewmodel.FutbolViewModel

@Composable
fun EntrenadoresScreen(vm: FutbolViewModel = viewModel()) {

    val entrenadores = vm.entrenadores.observeAsState(emptyList<Entrenador>()).value ?: emptyList()
    val equipos      = vm.equipos.observeAsState(emptyList<Equipo>()).value ?: emptyList()
    val error        = vm.error.observeAsState("").value ?: ""
    val mensaje      = vm.mensaje.observeAsState("").value ?: ""

    var expandedFab     by remember { mutableStateOf(false) }
    var mostrarAgregar  by remember { mutableStateOf(false) }
    var mostrarEliminar by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.cargarEntrenadores(); vm.cargarEquipos() }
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
                colorAgregar = Color(0xFFE65100),
                colorEliminar = Color(0xFFC62828)
            )
        }
    ) { padding ->

        Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).padding(padding)) {

            Box(modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(
                    colors = listOf(Color(0xFFBF360C), Color(0xFFE65100))))
                .padding(top = 48.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)) {
                Column {
                    Icon(Icons.Default.ManageAccounts, contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Entrenadores", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${entrenadores.size} integrantes del cuerpo técnico",
                        fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
                }
            }

            LazyColumn(modifier = Modifier.padding(horizontal = 16.dp).padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entrenadores) { entrenador -> EntrenadorCard(entrenador) }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        if (mostrarAgregar) {
            AgregarEntrenadorDialog(
                equipos = equipos,
                onDismiss = { mostrarAgregar = false },
                onGuardar = { vm.guardarEntrenador(it); mostrarAgregar = false }
            )
        }

        if (mostrarEliminar) {
            EliminarDialog(
                titulo = "Eliminar Entrenador",
                items = entrenadores.map { "${it.nombre} — ${it.especialidad}" to (it.idEntrenador ?: 0L) },
                onDismiss = { mostrarEliminar = false },
                onEliminar = { vm.eliminarEntrenador(it); mostrarEliminar = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarEntrenadorDialog(
    equipos: List<Equipo>,
    onDismiss: () -> Unit,
    onGuardar: (Entrenador) -> Unit
) {
    var nombre         by remember { mutableStateOf("") }
    var especialidad   by remember { mutableStateOf("") }
    var equipoSel      by remember { mutableStateOf<Equipo?>(null) }
    var expandedEquipo by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                Text("Nuevo Entrenador", fontWeight = FontWeight.Bold,
                    fontSize = 18.sp, color = Color(0xFFE65100))
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre completo") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(value = especialidad, onValueChange = { especialidad = it },
                    label = { Text("Especialidad (Principal, Asistente...)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(12.dp))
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
                            DropdownMenuItem(text = { Text(equipo.nombre) },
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
                                onGuardar(Entrenador(
                                    idEntrenador = null,
                                    nombre = nombre,
                                    especialidad = especialidad,
                                    equipo = equipoSel
                                ))
                            }
                        },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

@Composable
fun EntrenadorCard(entrenador: Entrenador) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp)
                .background(Color(0xFFE65100), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ManageAccounts, contentDescription = null,
                    tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entrenador.nombre, fontWeight = FontWeight.Bold,
                    fontSize = 15.sp, color = Color(0xFF212121))
                Spacer(modifier = Modifier.height(4.dp))
                Text("🎯 ${entrenador.especialidad}", fontSize = 13.sp, color = Color(0xFF616161))
                Text("🏟️ ${entrenador.equipo?.nombre ?: "Sin equipo"}",
                    fontSize = 12.sp, color = Color(0xFF9E9E9E))
            }
        }
    }
}