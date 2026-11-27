package com.example.oursour

import com.example.oursour.model.Producto
import com.example.oursour.viewmodel.ProductoFormViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProductoFormViewModelTest {

    @get:Rule
    val dispatcher = ReglaDispatcherPrincipal()

    @Test
    fun formularioVacioMuestraErroresYNoGuarda() {
        val repo = ProductoRepositoryFalso()
        val vm = ProductoFormViewModel(repo)
        vm.iniciar(null)

        vm.onGuardarClick()

        val estado = vm.uiState.value
        assertEquals("El nombre comercial es obligatorio", estado.errorNombre)
        assertEquals("El precio unitario es obligatorio", estado.errorPrecio)
        assertEquals("El stock es obligatorio", estado.errorStock)
        assertFalse(estado.guardadoOk)
        assertNull(repo.ultimoCreado)
    }

    @Test
    fun precioCeroNoEsValido() {
        val vm = ProductoFormViewModel(ProductoRepositoryFalso())
        vm.iniciar(null)
        vm.onNombreChange("Cachaça")
        vm.onPrecioChange("0")
        vm.onStockChange("10")

        vm.onGuardarClick()

        assertEquals("El precio unitario debe ser mayor a 0", vm.uiState.value.errorPrecio)
    }

    @Test
    fun elPrecioSoloAceptaDigitos() {
        val vm = ProductoFormViewModel(ProductoRepositoryFalso())

        vm.onPrecioChange("12a")

        assertEquals("", vm.uiState.value.precio)
    }

    @Test
    fun formularioValidoCreaElProducto() {
        val repo = ProductoRepositoryFalso()
        val vm = ProductoFormViewModel(repo)
        vm.iniciar(null)
        vm.onNombreChange("  Cachaça  ")
        vm.onPrecioChange("11990")
        vm.onStockChange("30")

        vm.onGuardarClick()

        assertTrue(vm.uiState.value.guardadoOk)
        assertEquals("Cachaça", repo.ultimoCreado?.nombreComercial)
        assertEquals(11990.0, repo.ultimoCreado?.precioUnitario ?: 0.0, 0.0)
    }

    @Test
    fun alEditarSeCarganLosDatosDelProducto() {
        val repo = ProductoRepositoryFalso(listOf(Producto(5, "Gin", "Gin seco", 14990.0, 70, true)))
        val vm = ProductoFormViewModel(repo)

        vm.iniciar(5)

        val estado = vm.uiState.value
        assertTrue(estado.esEdicion)
        assertEquals("Gin", estado.nombre)
        assertEquals("14990", estado.precio)
        assertEquals("70", estado.stock)
    }
}
