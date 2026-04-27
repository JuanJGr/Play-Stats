package com.example.playstats.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SpeedDialFab(
    expanded: Boolean,
    onToggle: () -> Unit,
    onAgregar: () -> Unit,
    onEliminar: () -> Unit,
    colorAgregar: Color = Color(0xFF2E7D32),
    colorEliminar: Color = Color(0xFFC62828)
) {
    Column(horizontalAlignment = Alignment.End) {

        // Opciones desplegables
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                // Botón eliminar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(4.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            "Eliminar",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = Color(0xFF424242)
                        )
                    }
                    SmallFloatingActionButton(
                        onClick = {
                            onEliminar()
                            onToggle()
                        },
                        containerColor = colorEliminar,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Eliminar")
                    }
                }

                // Botón agregar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(4.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            "Agregar",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = Color(0xFF424242)
                        )
                    }
                    SmallFloatingActionButton(
                        onClick = {
                            onAgregar()
                            onToggle()
                        },
                        containerColor = colorAgregar,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar")
                    }
                }
            }
        }

        // Botón principal ...
        FloatingActionButton(
            onClick = onToggle,
            containerColor = Color(0xFF37474F),
            contentColor = Color.White
        ) {
            Text(
                text = if (expanded) "✕" else "•••",
                fontSize = if (expanded) 18.sp else 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}