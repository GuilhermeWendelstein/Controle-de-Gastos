
package com.example.controledegastos

fun Gasto.toEntity(): GastoEntity {
    return GastoEntity(
        id = id,
        nome = nome,
        valor = valor,
        categoria = categoria,
        fotoPath = fotoPath,
        moeda = moeda
    )
}

fun GastoEntity.toGasto(): Gasto {
    return Gasto(
        id = id,
        nome = nome,
        valor = valor,
        categoria = categoria,
        fotoPath = fotoPath,
        moeda = moeda
    )
}
