package com.tecsup.tecsupstore

    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.*
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.Menu
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.unit.dp
    import androidx.navigation.compose.*
    import kotlinx.coroutines.launch

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AppNavegacion() {
        val navController = rememberNavController()
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        var favoritos by remember { mutableStateOf(setOf<Int>()) }
        val entrada by navController.currentBackStackEntryAsState()
        val ruta = entrada?.destination?.route ?: "inicio"

        fun alternar(id: Int) {
            favoritos = if (id in favoritos) favoritos - id else favoritos + id
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                AppDrawer(ruta) { destino ->
                    scope.launch { drawerState.close() }
                    navController.navigate(destino) {
                        popUpTo("inicio")
                        launchSingleTop = true
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(destinos.first { it.ruta == ruta }.titulo) },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                            }
                        }
                    )
                }
            ) { padding ->
                NavHost(navController, startDestination = "inicio", modifier = Modifier.padding(padding)) {
                    composable("inicio") { Inicio(favoritos, ::alternar) }
                    composable("favoritos") {
                        ListaProductos(productos.filter { it.id in favoritos }, favoritos, ::alternar)
                    }
                    composable("pedidos") { Text("Aún no tienes pedidos", Modifier.padding(16.dp)) }
                    composable("perfil") { Text("Manu - Estudiante TECSUP", Modifier.padding(16.dp)) }
                }
            }
        }
    }

    @Composable
    fun Inicio(favoritos: Set<Int>, onFavorito: (Int) -> Unit) {
        var categoria by remember { mutableStateOf("Todos") }
        Column {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categorias) {
                    FilterChip(selected = it == categoria, onClick = { categoria = it }, label = { Text(it) })
                }
            }
            ListaProductos(
                productos.filter { categoria == "Todos" || it.categoria == categoria },
                favoritos, onFavorito
            )
        }
    }

    @Composable
    fun ListaProductos(lista: List<Producto>, favoritos: Set<Int>, onFavorito: (Int) -> Unit) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            lista.groupBy { it.categoria }.forEach { (seccion, items) ->
                item { Text(seccion, style = MaterialTheme.typography.titleLarge) }
                items(items, key = { it.id }) { p ->
                    TarjetaProducto(p, p.id in favoritos) { onFavorito(p.id) }
                }
            }
        }
    }
