package com.tecsup.tecsupstore
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class Destino(val ruta: String, val titulo: String, val icono: ImageVector)

val destinos = listOf(
    Destino("inicio", "Inicio", Icons.Default.Home),
    Destino("pedidos", "Mis pedidos", Icons.Default.ShoppingCart),
    Destino("favoritos", "Favoritos", Icons.Default.Favorite),
    Destino("perfil", "Perfil", Icons.Default.Person)
)

@Composable
fun AppDrawer(rutaActual: String, onDestino: (String) -> Unit) {
    ModalDrawerSheet {
        Column(Modifier.padding(24.dp)) {
            Box(
                Modifier.size(64.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("M", color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.height(8.dp))
            Text("Manu", style = MaterialTheme.typography.titleMedium)
            Text("Estudiante TECSUP", style = MaterialTheme.typography.bodySmall)
        }
        HorizontalDivider()
        destinos.forEach { destino ->
            NavigationDrawerItem(
                label = { Text(destino.titulo) },
                icon = { Icon(destino.icono, null) },
                selected = rutaActual == destino.ruta,
                onClick = { onDestino(destino.ruta) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}
