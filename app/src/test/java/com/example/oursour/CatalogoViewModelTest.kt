package com.example.oursour

import com.example.oursour.model.Producto
import com.example.oursour.viewmodel.CatalogoViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class CatalogoViewModelTest {

    @get:Rule
    val dispatcher = ReglaDispatcherPrincipal()

    private val productos = listOf(
        Producto(1, "Pisco 35°", null, 7990.0, 120, true),
        Producto(5, "Gin", null, 14990.0, 70, true),
        Producto(10, "Licor de café", null, 9990.0, 0, false)
    )

    @Test
    fun alAbrirSeMuestranSoloLosProductosActivos() {
        val vm = CatalogoViewModel(ProductoRepositoryFalso(productos))

        val estado = vm.uiState.value
        assertEquals(false, estado.cargando)
        assertEquals(listOf("Pisco 35°", "Gin"), estado.productos.map { it.nombreComercial })
    }

    @Test
    fun laBusquedaFiltraPorNombreSinImportarMayusculas() {
        val vm = CatalogoViewModel(ProductoRepositoryFalso(productos))

        vm.onBusquedaChange("gIN")

        assertEquals(listOf("Gin"), vm.uiState.value.productos.map { it.nombreComercial })
    }

    @Test
    fun sinConexionSeMuestraElError() {
        val vm = CatalogoViewModel(ProductoRepositoryFalso(productos, sinConexion = true))

        assertEquals("No se pudo conectar con el servidor", vm.uiState.value.error)
    }

    @Test
    fun qrDeUnProductoActivoAbreSuDetalle() {
        val vm = CatalogoViewModel(ProductoRepositoryFalso(productos))

        vm.onQrLeido("oursour:producto:5")

        assertEquals(5L, vm.uiState.value.idProductoQr)
        assertNull(vm.uiState.value.mensajeQr)
    }

    @Test
    fun qrDeUnProductoInactivoMuestraMensaje() {
        val vm = CatalogoViewModel(ProductoRepositoryFalso(productos))

        vm.onQrLeido("oursour:producto:10")

        assertEquals("Ese producto no está disponible", vm.uiState.value.mensajeQr)
    }

    @Test
    fun qrAjenoMuestraMensaje() {
        val vm = CatalogoViewModel(ProductoRepositoryFalso(productos))

        vm.onQrLeido("https://www.google.com")

        assertEquals("Este código QR no es de Our Sour", vm.uiState.value.mensajeQr)
    }
}
