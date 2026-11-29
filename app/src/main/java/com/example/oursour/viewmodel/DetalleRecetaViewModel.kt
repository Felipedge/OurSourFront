package com.example.oursour.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.model.CarroLocal
import com.example.oursour.model.Ingrediente
import com.example.oursour.model.ProductoRepositoryRemoto
import com.example.oursour.model.RecetaRepositoryLocal
import com.example.oursour.model.RecetaRepositoryRemoto
import kotlinx.coroutines.launch

class DetalleRecetaViewModel : ViewModel() {

    private val receta
        get() = RecetaRepositoryLocal.recetas.firstOrNull { it.id == RecetaRepositoryLocal.recetaElegida }

    val titulo: String
        get() = receta?.titulo ?: "Receta no encontrada"
    val tipo: String
        get() = receta?.tipo ?: ""
    val pasos: String
        get() = receta?.pasos ?: ""

    val ingredientes: List<Ingrediente>
        get() {
            val ids = receta?.ingredientes ?: emptyList()
            return RecetaRepositoryLocal.ingredientes.filter { it.id in ids }
        }

    val faltantes: List<Ingrediente>
        get() = ingredientes.filter { it.id !in RecetaRepositoryLocal.seleccionActual }

    var mensaje by mutableStateOf("")

    init {
        viewModelScope.launch { RecetaRepositoryLocal.sincronizar() }
        RecetaRepositoryLocal.recetaElegida?.let { id ->
            viewModelScope.launch { RecetaRepositoryRemoto.detalle(id) }
        }
    }

    fun seVende(ingrediente: Ingrediente): Boolean =
        ingrediente.idProducto != null

    fun agregarAlCarro(ingrediente: Ingrediente) {
        val idProducto = ingrediente.idProducto
        if (idProducto == null) {
            mensaje = "No se vende " + ingrediente.nombre
            return
        }
        viewModelScope.launch {
            ProductoRepositoryRemoto.listar()
                .onSuccess { lista ->
                    val producto = lista.firstOrNull { it.idProducto == idProducto && it.hayStock }
                    if (producto == null) {
                        mensaje = "No hay stock disponible para " + ingrediente.nombre
                    } else {
                        CarroLocal.agregar(producto)
                        mensaje = producto.nombreComercial + " agregado al carro"
                    }
                }
                .onFailure {
                    mensaje = "No se pudo cargar el catalogo"
                }
        }
    }
}