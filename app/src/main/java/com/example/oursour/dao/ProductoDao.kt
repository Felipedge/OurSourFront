package com.example.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.oursour.model.ProductoEntity

// Copia local del catálogo: se usa cuando no hay conexión con el backend
@Dao
abstract class ProductoDao {

    @Query("SELECT * FROM producto_cache WHERE activo = 1 ORDER BY nombreComercial")
    abstract suspend fun listarActivos(): List<ProductoEntity>

    @Query("SELECT * FROM producto_cache WHERE idProducto = :idProducto")
    abstract suspend fun obtener(idProducto: Long): ProductoEntity?

    @Insert
    abstract suspend fun insertarTodos(productos: List<ProductoEntity>)

    @Query("DELETE FROM producto_cache")
    abstract suspend fun borrarTodo()

    @Transaction
    open suspend fun reemplazarTodo(productos: List<ProductoEntity>) {
        borrarTodo()
        insertarTodos(productos)
    }
}
