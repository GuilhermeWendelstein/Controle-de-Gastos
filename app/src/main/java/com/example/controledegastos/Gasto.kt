
package com.example.controledegastos

import java.util.UUID

data class Gasto(
    val valor: Double,
    val categoria: String,
    val nome: String,
    val id: String = UUID.randomUUID().toString(),
    val fotoPath: String? = null,
    val moeda: String = "BRL"
)
