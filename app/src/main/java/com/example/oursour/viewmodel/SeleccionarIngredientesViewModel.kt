package com.example.oursour.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.model.Ingrediente
import com.example.oursour.model.RecetaRepositoryLocal
import kotlinx.coroutines.launch

class SeleccionarIngredientesViewModel : ViewModel() {
    var seleccionados by mutableStateOf(setOf<Long>())

    // ingredientes que vienen de ms_recetas
    val ingredientes: List<Ingrediente>
        get() = RecetaRepositoryLocal.ingredientes

    init {
        viewModelScope.launch { RecetaRepositoryLocal.sincronizar() }
    }

    fun alternar(id: Long) {
        seleccionados = if (id in seleccionados) seleccionados - id else seleccionados + id
    }
    fun guardarSeleccion() {
        RecetaRepositoryLocal.seleccionActual = seleccionados
        RecetaRepositoryLocal.contarBusqueda(seleccionados)
    }
}
