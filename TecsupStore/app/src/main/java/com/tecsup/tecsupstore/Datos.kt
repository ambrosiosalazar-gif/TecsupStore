package com.tecsup.tecsupstore
data class Producto(val id: Int, val nombre: String, val precio: Double, val categoria: String)

val categorias = listOf("Todos", "Tecnología", "Ropa", "Útiles")

val productos = listOf(
    Producto(1, "Mouse inalámbrico", 45.0, "Tecnología"),
    Producto(2, "Teclado mecánico", 150.0, "Tecnología"),
    Producto(3, "Polo TECSUP", 35.0, "Ropa"),
    Producto(4, "Casaca TECSUP", 120.0, "Ropa"),
    Producto(5, "Cuaderno A4", 8.5, "Útiles"),
    Producto(6, "Calculadora científica", 60.0, "Útiles")
)
