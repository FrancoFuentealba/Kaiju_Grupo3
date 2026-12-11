package com.example.kaiju_grupo3.ui.screens

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.TextButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kaiju_grupo3.model.ResumenInventario
import com.example.kaiju_grupo3.navigation.Screen
import com.example.kaiju_grupo3.ui.components.DolarCard
import com.example.kaiju_grupo3.ui.components.KaijuTabScaffold
import com.example.kaiju_grupo3.ui.components.ProductoCard
import com.example.kaiju_grupo3.ui.utils.obtenerWindowSizeClass
import com.example.kaiju_grupo3.viewmodel.DolarViewModel
import com.example.kaiju_grupo3.viewmodel.InventarioViewModel
import com.example.kaiju_grupo3.viewmodel.MainViewModel

// Pestaña principal: dólar, resumen, búsqueda, filtro de stock bajo y lista de productos.
@Composable
fun InventarioScreen(
    mainViewModel: MainViewModel,
    inventarioViewModel: InventarioViewModel,
    dolarViewModel: DolarViewModel = viewModel()
) {
    val productos by inventarioViewModel.productos.collectAsStateWithLifecycle()
    val busqueda by inventarioViewModel.busqueda.collectAsStateWithLifecycle()
    val soloStockBajo by inventarioViewModel.soloStockBajo.collectAsStateWithLifecycle()
    val resumen by inventarioViewModel.resumen.collectAsStateWithLifecycle()
    val cargando by inventarioViewModel.cargando.collectAsStateWithLifecycle()
    val errorSync by inventarioViewModel.errorSync.collectAsStateWithLifecycle()
    val rolActual by mainViewModel.rolActual.collectAsStateWithLifecycle()

    // Estado de la API externa del dólar (mindicador.cl)
    val dolar by dolarViewModel.dolar.collectAsStateWithLifecycle()
    val cargandoDolar by dolarViewModel.cargando.collectAsStateWithLifecycle()
    val errorDolar by dolarViewModel.error.collectAsStateWithLifecycle()

    // Diseño adaptable 1 columna en teléfono, 2 en tablet pequeña, 3 en pantalla grande.
    val columnas = when (obtenerWindowSizeClass().widthSizeClass) {
        WindowWidthSizeClass.Compact -> 1
        WindowWidthSizeClass.Medium -> 2
        else -> 3
    }

    KaijuTabScaffold(
        titulo = "Inventario",
        tabActual = Screen.Inventario,
        viewModel = mainViewModel,
        floatingActionButton = {
            if (rolActual.puedeCrearProducto()) {
                FloatingActionButton(onClick = { mainViewModel.navigateTo(Screen.ProductoNuevo) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Nuevo producto")
                }
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnas),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            // Espacio abajo para que el botón flotante no tape la última tarjeta
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Rol activo: ${rolActual.nombreVisible}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = rolActual.descripcion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            // Los ítems con span = maxLineSpan ocupan todo el ancho de la grilla.

            // Tarjeta del dólar (API externa)
            item(span = { GridItemSpan(maxLineSpan) }) {
                DolarCard(
                    dolar = dolar,
                    cargando = cargandoDolar,
                    error = errorDolar,
                    onReintentar = { dolarViewModel.cargarDolar() }
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                ResumenInventarioCard(resumen)
            }
            // Aviso si no se pudo hablar con el servidor: se muestran los datos guardados en el teléfono.
            if (errorSync != null) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$errorSync. Mostrando los datos guardados.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { inventarioViewModel.sincronizar() }) { Text("Reintentar") }
                        }
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = inventarioViewModel::onBusquedaChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Buscar por nombre, código o categoría") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (busqueda.isNotEmpty()) {
                                IconButton(onClick = { inventarioViewModel.onBusquedaChange("") }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                                }
                            }
                        }
                    )
                    FilterChip(
                        selected = soloStockBajo,
                        onClick = { inventarioViewModel.onSoloStockBajoChange(!soloStockBajo) },
                        label = { Text("Solo stock bajo") }
                    )
                }
            }

            if (cargando && productos.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (productos.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "No hay productos que coincidan con la búsqueda.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp)
                    )
                }
            } else {
                items(items = productos, key = { it.id }) { producto ->
                    ProductoCard(
                        producto = producto,
                        modifier = Modifier.animateItem(),
                        onClick = { mainViewModel.navigateTo(Screen.Detalle(producto.id)) }
                    )
                }
            }
        }
    }
}

// Tarjeta con los 3 números clave del inventario.
@Composable
private fun ResumenInventarioCard(resumen: ResumenInventario) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            DatoResumen(valor = resumen.totalProductos, etiqueta = "Productos")
            DatoResumen(valor = resumen.totalUnidades, etiqueta = "Unidades")
            DatoResumen(
                valor = resumen.productosStockBajo,
                etiqueta = "Stock bajo",
                destacar = resumen.productosStockBajo > 0
            )
        }
    }
}

@Composable
private fun DatoResumen(valor: Int, etiqueta: String, destacar: Boolean = false) {
    // El número "sube" hasta su valor con una animación.
    val animado by animateIntAsState(targetValue = valor, animationSpec = tween(durationMillis = 700), label = "contador")
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = animado.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = if (destacar) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}