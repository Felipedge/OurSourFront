package com.example.oursour.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.model.IngredienteFrecuenteRemoto
import com.example.oursour.model.RecetaRepositoryRemoto
import kotlinx.coroutines.launch

class IngredienteFrecuenteViewModel: ViewModel(){
    val titulo = "Ingredientes frecuentes"

    // ingredientes que aparecen en más recetas, según el backend (ms_recetas /api/ingredientes/frecuentes)
    var listaFrecuentes by mutableStateOf(listOf<IngredienteFrecuenteRemoto>())
        private set

    init {
        viewModelScope.launch {
            listaFrecuentes = RecetaRepositoryRemoto.ingredientesFrecuentes().getOrNull() ?: listOf()
        }
    }
}
