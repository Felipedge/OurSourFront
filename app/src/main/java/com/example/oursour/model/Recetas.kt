package com.example.oursour.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt

// id = idIngrediente de ms_recetas; idProducto = producto del catálogo que se puede comprar (si existe)
data class Ingrediente(val id: Long, val nombre: String, val categoria: String, val idProducto: Long? = null)

data class Receta(
    val id: Long,
    val titulo: String,
    val tipo: String,
    val pasos: String,
    val ingredientes: List<Long>
)

data class RecetaRecomendada(
    val receta: Receta,
    val porcentaje: Int,
    val faltantes: List<Ingrediente>
)

// Recetas e ingredientes de ms_recetas. Las pantallas leen estas listas; se llenan con sincronizar().
object RecetaRepositoryLocal {
    var ingredientes by mutableStateOf(listOf<Ingrediente>())
        private set

    var recetas by mutableStateOf(listOf<Receta>())
        private set

    var seleccionActual: Set<Long> = emptySet()
    var recetaElegida: Long? = null

    // veces que el usuario ha buscado cada ingrediente (se cuenta en este equipo)
    var busquedas by mutableStateOf(mapOf<Long, Int>())

    fun contarBusqueda(ids: Set<Long>) {
        val nuevo = busquedas.toMutableMap()
        ids.forEach { id -> nuevo[id] = (nuevo[id] ?: 0) + 1 }
        busquedas = nuevo
    }

    // trae ingredientes y recetas del servidor. Devuelve false si no se pudo.
    suspend fun sincronizar(): Boolean {
        val ings = RecetaRepositoryRemoto.ingredientes().getOrNull() ?: return false
        val recs = RecetaRepositoryRemoto.listar().getOrNull() ?: return false
        ingredientes = ings.map { Ingrediente(it.idIngrediente, it.nombre, it.categoria, it.idProducto) }
        recetas = recs.map { r ->
            Receta(
                id = r.idReceta,
                titulo = r.titulo,
                tipo = r.tipo,
                pasos = r.pasosPreparacion,
                ingredientes = r.detalles.map { it.idIngrediente }
            )
        }
        return true
    }

    // ms_recetas calcula la coincidencia y los faltantes
    suspend fun recomendar(): List<RecetaRecomendada> {
        if (seleccionActual.isEmpty()) return emptyList()
        val remotas = RecetaRepositoryRemoto.recomendar(seleccionActual.toList()).getOrNull() ?: return emptyList()
        return remotas.map { r ->
            RecetaRecomendada(
                receta = recetas.firstOrNull { it.id == r.idReceta }
                    ?: Receta(r.idReceta, r.titulo, r.tipo, "", emptyList()),
                porcentaje = r.porcentajeCoincidencia.roundToInt(),
                faltantes = r.ingredientesFaltantes.map { Ingrediente(it.idIngrediente, it.nombre, it.categoria, it.idProducto) }
            )
        }
    }
}
