package com.tecsup.tecsupstore

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

val Primario = Color(0xFF0F766E)
val PrimarioOscuro = Color(0xFF134E4A)
val PrimarioClaro = Color(0xFFCCFBF1)
val Fondo = Color(0xFFF3F7F6)
val Acento = Color(0xFFEA580C)

@Composable
fun AppNavegacion() {
    val context = LocalContext.current
    var usuario by remember { mutableStateOf(Cuentas.actual(context)) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Primario,
            secondaryContainer = PrimarioClaro,
            background = Fondo,
            surface = Color.White
        )
    ) {
        val actual = usuario
        if (actual == null) {
            PantallaAcceso { usuario = it }
        } else {
            Tienda(actual) {
                Cuentas.salir(context)
                usuario = null
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Tienda(usuario: Usuario, onSalir: () -> Unit) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Los favoritos viven aquí para que los usen las tarjetas y el drawer
    var favoritos by remember { mutableStateOf(Cuentas.leerFavoritos(context, usuario.correo)) }

    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route ?: "inicio"

    fun ir(ruta: String) {
        navController.navigate(ruta) {
            popUpTo("inicio")
            launchSingleTop = true
        }
    }

    fun alternar(id: Int) {
        favoritos = if (id in favoritos) favoritos - id else favoritos + id
        Cuentas.guardarFavoritos(context, usuario.correo, favoritos)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(usuario, rutaActual, favoritos.size) { ruta ->
                scope.launch { drawerState.close() }
                if (ruta == "salir") onSalir() else ir(ruta)
            }
        }
    ) {
        Scaffold(
            containerColor = Fondo,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("TECSUP Store", fontWeight = FontWeight.Bold)
                            Text(
                                opcionesMenu.find { it.ruta == rutaActual && it.ruta != "inicio" }?.titulo
                                    ?: "Hola, ${usuario.nombre}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menú")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Primario,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "inicio",
                modifier = Modifier.padding(padding)
            ) {
                composable("inicio") { PantallaInicio(favoritos, ::alternar) }
                composable("favoritos") {
                    val lista = productos.filter { it.id in favoritos }
                    if (lista.isEmpty()) Mensaje("Aún no tienes favoritos")
                    else ListaProductos(lista, favoritos, ::alternar)
                }
                composable("pedidos") { Mensaje("Aún no tienes pedidos") }
                composable("perfil") { Mensaje("${usuario.nombre}\n${usuario.correo}") }
            }
        }
    }
}

@Composable
fun PantallaInicio(favoritos: List<Int>, onFavorito: (Int) -> Unit) {
    var categoria by rememberSaveable { mutableStateOf("Todos") }
    var busqueda by rememberSaveable { mutableStateOf("") }

    Column {
        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            placeholder = { Text("Buscar productos") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp)
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categorias.forEach {
                FilterChip(
                    selected = categoria == it,
                    onClick = { categoria = it },
                    label = { Text(it) }
                )
            }
        }
        ListaProductos(
            productos.filter {
                (categoria == "Todos" || it.categoria == categoria) &&
                        it.nombre.contains(busqueda.trim(), ignoreCase = true)
            },
            favoritos,
            onFavorito
        )
    }
}

@Composable
fun ListaProductos(lista: List<Producto>, favoritos: List<Int>, onFavorito: (Int) -> Unit) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(lista, key = { it.id }) { producto ->
            TarjetaProducto(
                producto = producto,
                esFavorito = producto.id in favoritos,
                onFavorito = { onFavorito(producto.id) },
                onCompartir = {
                    val envio = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Mira ${producto.nombre} en TECSUP Store")
                    }
                    context.startActivity(Intent.createChooser(envio, "Compartir"))
                },
                onReportar = {
                    Toast.makeText(context, "Reportaste ${producto.nombre}", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun Mensaje(texto: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(texto, textAlign = TextAlign.Center)
    }
}
