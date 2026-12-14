package com.tecsup.tecsupstore
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun TarjetaProducto(producto: Producto, esFavorito: Boolean, onFavorito: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    fun avisar(texto: String) = Toast.makeText(context, texto, Toast.LENGTH_SHORT).show()

    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text("S/ %.2f".format(producto.precio))
            }
            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text(if (esFavorito) "Quitar de favoritos" else "Favoritos") },
                        leadingIcon = { Icon(Icons.Default.Favorite, null) },
                        onClick = { onFavorito(); expanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Compartir") },
                        leadingIcon = { Icon(Icons.Default.Share, null) },
                        onClick = { avisar("Compartir ${producto.nombre}"); expanded = false }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Reportar") },
                        leadingIcon = { Icon(Icons.Default.Warning, null) },
                        onClick = { avisar("Producto reportado"); expanded = false }
                    )
                }
            }
        }
    }
}
