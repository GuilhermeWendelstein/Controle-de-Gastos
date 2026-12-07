
package com.example.controledegastos

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "gastos")
data class GastoEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val valor: Double,
    val categoria: String,
    val fotoPath: String? = null,
    @ColumnInfo(defaultValue = "'BRL'")
    val moeda: String = "BRL"
)
