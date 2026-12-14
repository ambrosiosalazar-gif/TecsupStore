package com.tecsup.tecsupstore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun TarjetaProducto(
    producto: Producto,
    esFavorito: Boolean,
    onFavorito: () -> Unit,
    onCompartir: () -> Unit,
    onReportar: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = if (menuAbierto || esFavorito) BorderStroke(2.dp, Primario) else null
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(PrimarioClaro, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                val dibujo = when (producto.categoria) {
                    "Tecnología" -> "💻"
                    "Ropa" -> "👕"
                    else -> "✏️"
                }
                Text(dibujo, fontSize = 30.sp)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(producto.nombre, fontWeight = FontWeight.Bold)
                Text(
                    "S/ %.2f".format(Locale.US, producto.precio),
                    color = Acento,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    if (esFavorito) "♥ En favoritos" else producto.categoria,
                    color = Primario,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Box {
                IconButton(onClick = { menuAbierto = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Opciones")
                }
                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (esFavorito) "Quitar de favoritos" else "Favoritos") },
                        leadingIcon = {
                            Icon(
                                if (esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = null
                            )
                        },
                        onClick = { menuAbierto = false; onFavorito() }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Compartir") },
                        leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                        onClick = { menuAbierto = false; onCompartir() }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Reportar") },
                        leadingIcon = { Icon(Icons.Filled.Warning, contentDescription = null) },
                        onClick = { menuAbierto = false; onReportar() }
                    )
                }
            }
        }
    }
}
