package com.example.kaiju_grupo3.model

sealed class RolUsuario(
    val codigo: String,
    val nombreVisible: String,
    val descripcion: String
) {
    abstract fun puedeCrearProducto(): Boolean
    abstract fun puedeEditarProducto(): Boolean
    abstract fun puedeEliminarProducto(): Boolean
    abstract fun puedeRegistrarMovimiento(): Boolean

    object Administrador : RolUsuario(
        codigo = "ADMIN",
        nombreVisible = "Administrador",
        descripcion = "Acceso total: crear, editar, eliminar y mover stock."
    ) {
        override fun puedeCrearProducto() = true
        override fun puedeEditarProducto() = true
        override fun puedeEliminarProducto() = true
        override fun puedeRegistrarMovimiento() = true
    }

    object Supervisor : RolUsuario(
        codigo = "SUPERVISOR",
        nombreVisible = "Supervisor",
        descripcion = "Crea, edita productos y registra movimientos. Sin eliminar."
    ) {
        override fun puedeCrearProducto() = true
        override fun puedeEditarProducto() = true
        override fun puedeEliminarProducto() = false
        override fun puedeRegistrarMovimiento() = true
    }

    object Bodeguero : RolUsuario(
        codigo = "BODEGUERO",
        nombreVisible = "Bodeguero",
        descripcion = "Consulta inventario y registra entradas/salidas de stock."
    ) {
        override fun puedeCrearProducto() = false
        override fun puedeEditarProducto() = false
        override fun puedeEliminarProducto() = false
        override fun puedeRegistrarMovimiento() = true
    }

    object Consulta : RolUsuario(
        codigo = "CONSULTA",
        nombreVisible = "Consulta",
        descripcion = "Solo lectura del inventario y cotización del dólar."
    ) {
        override fun puedeCrearProducto() = false
        override fun puedeEditarProducto() = false
        override fun puedeEliminarProducto() = false
        override fun puedeRegistrarMovimiento() = false
    }

    companion object {
        val todos: List<RolUsuario>
            get() = listOf(Administrador, Supervisor, Bodeguero, Consulta)

        fun desdeCodigo(codigo: String): RolUsuario =
            todos.firstOrNull { it.codigo.equals(codigo, ignoreCase = true) } ?: Consulta
    }
}