
package com.example.controledegastos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun OrganizarGastos(
    gastos: List<Gasto>,
    onCategoriaClick: (String) -> Unit
) {
    val categorias = listOf(
        "Alimentação",
        "Transporte",
        "Moradia",
        "Saúde",
        "Contas",
        "Outros"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Organizar gastos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Selecione uma categoria para ver os gastos registrados.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categorias) { categoria ->

                val gastosDaCategoria = gastos.filter {
                    it.categoria == categoria
                }

                val totalReais = gastosDaCategoria
                    .filter { it.moeda == "BRL" }
                    .sumOf { it.valor }

                val totalDolares = gastosDaCategoria
                    .filter { it.moeda == "USD" }
                    .sumOf { it.valor }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onCategoriaClick(categoria)
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = categoria,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "${gastosDaCategoria.size} gasto(s)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            if (totalReais > 0) {
                                Text(
                                    text = formatarMoedaOrganizar(
                                        totalReais,
                                        "BRL"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (totalDolares > 0) {
                                Text(
                                    text = formatarMoedaOrganizar(
                                        totalDolares,
                                        "USD"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (totalReais == 0.0 && totalDolares == 0.0) {
                                Text(
                                    text = "R$ 0,00",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatarMoedaOrganizar(
    valor: Double,
    moeda: String
): String {
    return if (moeda == "USD") {
        "US$ " + String.format(Locale.US, "%.2f", valor)
    } else {
        "R$ " + String.format(Locale("pt", "BR"), "%.2f", valor)
    }
}
