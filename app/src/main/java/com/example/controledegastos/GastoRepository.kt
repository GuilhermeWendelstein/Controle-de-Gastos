
package com.example.controledegastos

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GastoRepository(
    private val gastoDao: GastoDao
) {

    val todosOsGastos: Flow<List<Gasto>> =
        gastoDao.listarTodos().map { lista ->
            lista.map { gastoEntity ->
                gastoEntity.toGasto()
            }
        }

    suspend fun inserir(gasto: Gasto) {
        gastoDao.inserir(gasto.toEntity())
    }

    suspend fun atualizar(gasto: Gasto) {
        gastoDao.atualizar(gasto.toEntity())
    }

    suspend fun excluir(gasto: Gasto) {
        gastoDao.excluir(gasto.toEntity())
    }
}
