package com.example.oursour.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.model.Ingrediente
import com.example.oursour.model.RecetaRepositoryLocal
import kotlinx.coroutines.launch

class IngredienteFrecuenteViewModel: ViewModel(){
    val titulo = "Ingredientes frecuentes"

    init {
        viewModelScope.launch { RecetaRepositoryLocal.sincronizar() }
    }

    val listaFrecuentes: List<Ingrediente>
        get() = RecetaRepositoryLocal.ingredientes
            .filter { veces(it.id) > 0 }
            .sortedByDescending { veces(it.id) }
    fun veces(id: Long): Int {
        return RecetaRepositoryLocal.busquedas[id] ?: 0
    }
}
