package com.tecsup.tecsupstore

data class Producto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val categoria: String
)

val categorias = listOf("Todos", "Tecnología", "Ropa", "Útiles")

val productos = listOf(
    Producto(1, "Audífonos", 89.00, "Tecnología"),
    Producto(2, "Smartwatch", 199.00, "Tecnología"),
    Producto(3, "Funda celular", 25.00, "Tecnología"),
    Producto(4, "Mouse inalámbrico", 45.00, "Tecnología"),
    Producto(5, "Teclado mecánico", 150.00, "Tecnología"),
    Producto(6, "Polo TECSUP", 35.00, "Ropa"),
    Producto(7, "Casaca TECSUP", 120.00, "Ropa"),
    Producto(8, "Cuaderno A4", 8.50, "Útiles"),
    Producto(9, "Calculadora científica", 60.00, "Útiles")
)
