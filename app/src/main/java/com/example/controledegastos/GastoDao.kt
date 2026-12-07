
package com.example.controledegastos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Delete
import androidx.room.Update
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {

    @Insert
    suspend fun inserir(gasto: GastoEntity)

    @Update
    suspend fun atualizar(gasto: GastoEntity)

    @Delete
    suspend fun excluir(gasto: GastoEntity)

    @Query("SELECT * FROM gastos ORDER BY nome ASC")
    fun listarTodos(): Flow<List<GastoEntity>>
}
