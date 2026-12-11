package com.example.kaiju_grupo3.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RolUsuarioTest {

    @Test
    fun `administrador tiene todos los permisos`() {
        val rol = RolUsuario.Administrador
        assertTrue(rol.puedeCrearProducto())
        assertTrue(rol.puedeEditarProducto())
        assertTrue(rol.puedeEliminarProducto())
        assertTrue(rol.puedeRegistrarMovimiento())
    }

    @Test
    fun `supervisor puede crear editar y mover pero no eliminar`() {
        val rol = RolUsuario.Supervisor
        assertTrue(rol.puedeCrearProducto())
        assertTrue(rol.puedeEditarProducto())
        assertFalse(rol.puedeEliminarProducto())
        assertTrue(rol.puedeRegistrarMovimiento())
    }

    @Test
    fun `bodeguero solo puede registrar movimientos`() {
        val rol = RolUsuario.Bodeguero
        assertFalse(rol.puedeCrearProducto())
        assertFalse(rol.puedeEditarProducto())
        assertFalse(rol.puedeEliminarProducto())
        assertTrue(rol.puedeRegistrarMovimiento())
    }

    @Test
    fun `consulta no tiene permisos de escritura`() {
        val rol = RolUsuario.Consulta
        assertFalse(rol.puedeCrearProducto())
        assertFalse(rol.puedeEditarProducto())
        assertFalse(rol.puedeEliminarProducto())
        assertFalse(rol.puedeRegistrarMovimiento())
    }

    @Test
    fun `desdeCodigo resuelve roles conocidos y cae en Consulta si no existe`() {
        assertEquals(RolUsuario.Administrador, RolUsuario.desdeCodigo("ADMIN"))
        assertEquals(RolUsuario.Supervisor, RolUsuario.desdeCodigo("supervisor"))
        assertEquals(RolUsuario.Bodeguero, RolUsuario.desdeCodigo("BODEGUERO"))
        assertEquals(RolUsuario.Consulta, RolUsuario.desdeCodigo("desconocido"))
    }

    @Test
    fun `ValidacionesLogin resuelve el rol de cada cuenta demo`() {
        assertEquals(RolUsuario.Administrador, ValidacionesLogin.resolverRol("admin@kaiju.cl", "kaiju123", null))
        assertEquals(RolUsuario.Supervisor, ValidacionesLogin.resolverRol("supervisor@kaiju.cl", "kaiju123", null))
        assertEquals(RolUsuario.Bodeguero, ValidacionesLogin.resolverRol("bodega@kaiju.cl", "kaiju123", null))
        assertEquals(RolUsuario.Consulta, ValidacionesLogin.resolverRol("consulta@kaiju.cl", "kaiju123", null))
        assertNull(ValidacionesLogin.resolverRol("admin@kaiju.cl", "incorrecta", null))
    }
}