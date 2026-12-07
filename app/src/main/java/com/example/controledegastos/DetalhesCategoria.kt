
package com.example.controledegastos

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

private val categoriasDetalhes = listOf(
    "Alimentação",
    "Transporte",
    "Moradia",
    "Saúde",
    "Contas",
    "Outros"
)

@Composable
fun DetalhesCategoria(
    categoria: String,
    gastos: List<Gasto>,
    onVoltar: () -> Unit,
    onEditar: (Gasto) -> Unit,
    onExcluir: (Gasto) -> Unit
) {
    var gastoParaExcluir by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var gastoParaEditar by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val gastosDaCategoria = gastos
        .filter { it.categoria == categoria }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.nome.trim() })

    val totalReais = gastosDaCategoria
        .filter { it.moeda == "BRL" }
        .sumOf { it.valor }

    val totalDolares = gastosDaCategoria
        .filter { it.moeda == "USD" }
        .sumOf { it.valor }

    val gastoSelecionado = gastosDaCategoria.firstOrNull {
        it.id == gastoParaExcluir
    }

    val gastoEditando = gastos.firstOrNull {
        it.id == gastoParaEditar
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        TextButton(onClick = onVoltar) {
            Text("← Voltar para categorias")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = categoria,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Total da categoria",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (totalReais > 0) {
                    Text(
                        text = formatarMoedaDetalhes(totalReais, "BRL"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (totalDolares > 0) {
                    Text(
                        text = formatarMoedaDetalhes(totalDolares, "USD"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (totalReais == 0.0 && totalDolares == 0.0) {
                    Text("R$ 0,00")
                }

                Text("${gastosDaCategoria.size} gasto(s) registrado(s)")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Gastos registrados",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (gastosDaCategoria.isEmpty()) {
            Text(
                text = "Nenhum gasto registrado nesta categoria.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(
                    items = gastosDaCategoria,
                    key = { it.id }
                ) { gasto ->

                    val foto = remember(gasto.fotoPath) {
                        gasto.fotoPath?.let { caminho ->
                            BitmapFactory.decodeFile(caminho)?.asImageBitmap()
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        gastoParaEditar = gasto.id
                                    }
                                    .padding(end = 8.dp)
                            ) {
                                Text(
                                    text = gasto.nome,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = formatarMoedaDetalhes(
                                        gasto.valor,
                                        gasto.moeda
                                    ),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = if (gasto.moeda == "USD") {
                                        "Valor registrado em dólar americano"
                                    } else {
                                        "Valor registrado em real brasileiro"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (foto != null) {
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Image(
                                        bitmap = foto,
                                        contentDescription = "Comprovante de ${gasto.nome}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                TextButton(
                                    onClick = {
                                        gastoParaEditar = gasto.id
                                    }
                                ) {
                                    Text("Editar")
                                }

                                TextButton(
                                    onClick = {
                                        gastoParaExcluir = gasto.id
                                    }
                                ) {
                                    Text(
                                        text = "Excluir",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Divider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
    }

    if (gastoEditando != null) {
        DialogoEditarGasto(
            gasto = gastoEditando,
            onFechar = {
                gastoParaEditar = null
            },
            onSalvar = { novoNome, novoValor, novaCategoria ->
                val gastoAtualizado = gastoEditando.copy(
                    nome = novoNome.trim(),
                    valor = novoValor,
                    categoria = novaCategoria
                )

                onEditar(gastoAtualizado)
                gastoParaEditar = null
            }
        )
    }

    if (gastoSelecionado != null) {
        AlertDialog(
            onDismissRequest = {
                gastoParaExcluir = null
            },
            title = {
                Text("Excluir gasto?")
            },
            text = {
                Text("Deseja excluir \"${gastoSelecionado.nome}\"?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onExcluir(gastoSelecionado)
                        gastoParaExcluir = null
                    }
                ) {
                    Text(
                        text = "Excluir",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        gastoParaExcluir = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun DialogoEditarGasto(
    gasto: Gasto,
    onFechar: () -> Unit,
    onSalvar: (String, Double, String) -> Unit
) {
    var nome by rememberSaveable(gasto.id) {
        mutableStateOf(gasto.nome)
    }

    var valorTexto by rememberSaveable(gasto.id) {
        mutableStateOf(String.format(Locale.US, "%.2f", gasto.valor))
    }

    var categoria by rememberSaveable(gasto.id) {
        mutableStateOf(gasto.categoria)
    }

    var menuCategoriasAberto by remember {
        mutableStateOf(false)
    }

    val valor = valorTexto.replace(",", ".").toDoubleOrNull()
    val nomeValido = nome.isNotBlank()
    val valorValido = valor != null && valor > 0

    AlertDialog(
        onDismissRequest = onFechar,
        title = {
            Text("Editar gasto")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Moeda do gasto: ${if (gasto.moeda == "USD") "Dólar (US$)" else "Real (R$)"}",
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nome do gasto") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = valorTexto,
                    onValueChange = { novoValor ->
                        if (novoValor.all {
                                it.isDigit() || it == ',' || it == '.'
                            }
                        ) {
                            valorTexto = novoValor
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(if (gasto.moeda == "USD") "Valor (US$)" else "Valor (R$)")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true
                )

                Column {
                    OutlinedTextField(
                        value = categoria,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        label = { Text("Categoria") },
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    menuCategoriasAberto = true
                                }
                            ) {
                                Text("▼")
                            }
                        },
                        singleLine = true
                    )

                    DropdownMenu(
                        expanded = menuCategoriasAberto,
                        onDismissRequest = {
                            menuCategoriasAberto = false
                        }
                    ) {
                        categoriasDetalhes.forEach { opcao ->
                            DropdownMenuItem(
                                text = { Text(opcao) },
                                onClick = {
                                    categoria = opcao
                                    menuCategoriasAberto = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = nomeValido && valorValido,
                onClick = {
                    onSalvar(nome, valor!!, categoria)
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) {
                Text("Cancelar")
            }
        }
    )
}

private fun formatarMoedaDetalhes(
    valor: Double,
    moeda: String
): String {
    return if (moeda == "USD") {
        "US$ " + String.format(Locale.US, "%.2f", valor)
    } else {
        "R$ " + String.format(Locale("pt", "BR"), "%.2f", valor)
    }
}
