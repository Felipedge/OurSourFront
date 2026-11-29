package com.example.oursour.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.model.RecetaRecomendada
import com.example.oursour.model.RecetaRepositoryLocal
import kotlinx.coroutines.launch

class RecetasRecomendadasViewModel : ViewModel() {
    var recomendadas by mutableStateOf(listOf<RecetaRecomendada>())
        private set

    init {
        // ms_recetas calcula las recomendaciones con los ingredientes elegidos
        viewModelScope.launch {
            RecetaRepositoryLocal.sincronizar()
            recomendadas = RecetaRepositoryLocal.recomendar()
        }
    }

    fun elegirReceta(id: Long) {
        RecetaRepositoryLocal.recetaElegida = id
    }
}
