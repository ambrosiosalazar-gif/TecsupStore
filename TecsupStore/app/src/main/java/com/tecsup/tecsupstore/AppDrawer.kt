package com.tecsup.tecsupstore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class OpcionMenu(val ruta: String, val titulo: String, val icono: ImageVector)

val opcionesMenu = listOf(
    OpcionMenu("inicio", "Inicio", Icons.Filled.Home),
    OpcionMenu("pedidos", "Mis pedidos", Icons.Filled.ShoppingCart),
    OpcionMenu("favoritos", "Favoritos", Icons.Filled.Favorite),
    OpcionMenu("perfil", "Perfil", Icons.Filled.Person),
    OpcionMenu("salir", "Cerrar sesión", Icons.AutoMirrored.Filled.ExitToApp)
)

@Composable
fun AppDrawer(
    usuario: Usuario,
    rutaActual: String,
    totalFavoritos: Int,
    onSeleccionar: (String) -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Primario, PrimarioOscuro)))
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    usuario.nombre.take(1).uppercase(),
                    color = Primario,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(usuario.nombre, color = Color.White, fontWeight = FontWeight.Bold)
            Text(usuario.correo, color = PrimarioClaro, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(12.dp))

        opcionesMenu.forEach { opcion ->
            NavigationDrawerItem(
                label = { Text(opcion.titulo) },
                icon = { Icon(opcion.icono, contentDescription = null) },
                selected = rutaActual == opcion.ruta,
                badge = {
                    if (opcion.ruta == "favoritos" && totalFavoritos > 0) {
                        Badge(containerColor = Acento) { Text("$totalFavoritos") }
                    }
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = PrimarioClaro,
                    selectedIconColor = Primario,
                    selectedTextColor = Primario
                ),
                onClick = { onSeleccionar(opcion.ruta) },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
            )
        }
    }
}
