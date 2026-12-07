
package com.example.controledegastos

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.controledegastos.ui.theme.ControleDeGastosTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private val categorias = listOf(
    "Alimentação",
    "Transporte",
    "Moradia",
    "Saúde",
    "Contas",
    "Outros"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ControleDeGastosTheme {
                ControleDeGastosApp()
            }
        }
    }
}

@Composable
fun ControleDeGastosApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val repository = remember {
        GastoRepository(
            GastoDatabase.getDatabase(context).gastoDao()
        )
    }

    val gastos by repository.todosOsGastos.collectAsState(
        initial = emptyList()
    )

    val coroutineScope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rotaAtual = navBackStackEntry?.destination?.route

    val estaNaAbaCategorias =
        rotaAtual == "categorias" ||
                rotaAtual == "detalhes/{categoria}"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = rotaAtual == "inicio",
                    onClick = {
                        navController.navigate("inicio") {
                            popUpTo("inicio") {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("⌂") },
                    label = { Text("Início") }
                )

                NavigationBarItem(
                    selected = estaNaAbaCategorias,
                    onClick = {
                        navController.navigate("categorias") {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("▦") },
                    label = { Text("Categorias") }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "inicio",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("inicio") {
                ControleDeGastos(
                    gastos = gastos,
                    onAdicionar = { novoGasto ->
                        coroutineScope.launch {
                            repository.inserir(novoGasto)
                        }
                    }
                )
            }

            composable("categorias") {
                OrganizarGastos(
                    gastos = gastos,
                    onCategoriaClick = { categoria ->
                        navController.navigate(
                            "detalhes/${Uri.encode(categoria)}"
                        )
                    }
                )
            }

            composable(
                route = "detalhes/{categoria}",
                arguments = listOf(
                    navArgument("categoria") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val categoria = backStackEntry.arguments
                    ?.getString("categoria")
                    ?: "Outros"

                DetalhesCategoria(
                    categoria = categoria,
                    gastos = gastos,
                    onVoltar = {
                        navController.popBackStack()
                    },
                    onEditar = { gasto ->
                        coroutineScope.launch {
                            repository.atualizar(gasto)
                        }
                    },
                    onExcluir = { gasto ->
                        coroutineScope.launch {
                            repository.excluir(gasto)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ControleDeGastos(
    gastos: List<Gasto>,
    onAdicionar: (Gasto) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var nomeDigitado by rememberSaveable {
        mutableStateOf("")
    }

    var valorDigitado by rememberSaveable {
        mutableStateOf("")
    }

    // BRL = real brasileiro | USD = dólar americano
    var moedaSelecionada by rememberSaveable {
        mutableStateOf("BRL")
    }

    var categoriaSelecionada by rememberSaveable {
        mutableStateOf("Alimentação")
    }

    var menuCategoriasAberto by remember {
        mutableStateOf(false)
    }

    var comprovante by remember {
        mutableStateOf<Bitmap?>(null)
    }

    var salvandoGasto by remember {
        mutableStateOf(false)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { imagem ->
        if (imagem != null) {
            comprovante = imagem

            Toast.makeText(
                context,
                "Foto capturada! Agora você pode registrar o gasto.",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                "Nenhuma foto foi capturada.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Os totais são separados para não somar moedas diferentes.
    val totalReais = gastos
        .filter { it.moeda == "BRL" }
        .sumOf { it.valor }

    val totalDolares = gastos
        .filter { it.moeda == "USD" }
        .sumOf { it.valor }

    val quantidadeGastos = gastos.size

    val valor = valorDigitado
        .replace(",", ".")
        .toDoubleOrNull()

    val valorValido = valor != null && valor > 0
    val nomeValido = nomeDigitado.isNotBlank()

    fun adicionarGasto() {
        if (valorValido && nomeValido && !salvandoGasto) {

            val novoGasto = Gasto(
                nome = nomeDigitado.trim(),
                valor = valor!!,
                categoria = categoriaSelecionada,
                moeda = moedaSelecionada
            )

            val fotoCapturada = comprovante
            salvandoGasto = true

            coroutineScope.launch {
                try {
                    val caminhoFoto = if (fotoCapturada != null) {
                        withContext(Dispatchers.IO) {
                            salvarComprovante(
                                context = context,
                                bitmap = fotoCapturada,
                                gastoId = novoGasto.id
                            )
                        }
                    } else {
                        null
                    }

                    onAdicionar(
                        novoGasto.copy(
                            fotoPath = caminhoFoto
                        )
                    )

                    nomeDigitado = ""
                    valorDigitado = ""
                    moedaSelecionada = "BRL"
                    comprovante = null

                    Toast.makeText(
                        context,
                        "Gasto adicionado!",
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (erro: Exception) {
                    Toast.makeText(
                        context,
                        "Não foi possível salvar o comprovante.",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    salvandoGasto = false
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Controle de Gastos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Organize seu dinheiro com facilidade.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Total de gastos registrados",
                    style = MaterialTheme.typography.titleMedium
                )

                if (totalReais > 0 || totalDolares == 0.0) {
                    Text(
                        text = formatarMoeda(totalReais),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (totalDolares > 0) {
                    Text(
                        text = formatarDolar(totalDolares),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text("$quantidadeGastos gasto(s) registrado(s)")
            }
        }

        Text(
            text = "Adicionar gasto",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedTextField(
            value = nomeDigitado,
            onValueChange = {
                nomeDigitado = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nome do gasto") },
            placeholder = { Text("Ex.: Almoço no trabalho") },
            singleLine = true,
            isError = nomeDigitado.isNotEmpty() && !nomeValido,
            supportingText = {
                if (nomeDigitado.isNotEmpty() && !nomeValido) {
                    Text("Informe um nome para o gasto.")
                }
            },
            shape = RoundedCornerShape(14.dp)
        )

        OutlinedTextField(
            value = valorDigitado,
            onValueChange = { novoValor ->
                if (novoValor.all {
                        it.isDigit() || it == ',' || it == '.'
                    }) {
                    valorDigitado = novoValor
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(
                    if (moedaSelecionada == "USD") {
                        "Valor do gasto (US$)"
                    } else {
                        "Valor do gasto (R$)"
                    }
                )
            },
            placeholder = { Text("Ex.: 25,00") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            isError = valorDigitado.isNotEmpty() && !valorValido,
            supportingText = {
                if (valorDigitado.isNotEmpty() && !valorValido) {
                    Text("Digite um valor maior que zero.")
                } else {
                    Text(
                        if (moedaSelecionada == "USD") {
                            "Moeda do gasto: Dólar americano (US$)"
                        } else {
                            "Moeda do gasto: Real brasileiro (R$)"
                        }
                    )
                }
            },
            shape = RoundedCornerShape(14.dp)
        )

        Box {
            OutlinedTextField(
                value = categoriaSelecionada,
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
                shape = RoundedCornerShape(14.dp)
            )

            DropdownMenu(
                expanded = menuCategoriasAberto,
                onDismissRequest = {
                    menuCategoriasAberto = false
                }
            ) {
                categorias.forEach { categoria ->
                    DropdownMenuItem(
                        text = { Text(categoria) },
                        onClick = {
                            categoriaSelecionada = categoria
                            menuCategoriasAberto = false
                        }
                    )
                }
            }
        }

        // Fotografar comprovante.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "📷 Comprovante do gasto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Tire uma foto do recibo ou comprovante para conferi-lo antes de registrar o gasto.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Button(
                    onClick = {
                        cameraLauncher.launch(null)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (comprovante == null) {
                            "Fotografar comprovante"
                        } else {
                            "Tirar outra foto"
                        }
                    )
                }

                if (comprovante != null) {
                    Image(
                        bitmap = comprovante!!.asImageBitmap(),
                        contentDescription = "Foto do comprovante do gasto",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Fit
                    )

                    TextButton(
                        onClick = {
                            comprovante = null
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Remover foto")
                    }
                }
            }
        }

        // Conversor: permite consultar ou aplicar o resultado ao gasto.
        CotacaoDolarCard(
            valorAtual = valorDigitado,
            moedaAtual = moedaSelecionada,
            onAplicarConversao = { novoValor, novaMoeda ->
                valorDigitado = novoValor
                moedaSelecionada = novaMoeda

                Toast.makeText(
                    context,
                    "Valor e moeda do gasto atualizados!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        // O botão Adicionar gasto permanece como último elemento.
        Button(
            onClick = {
                adicionarGasto()
            },
            enabled = valorValido && nomeValido && !salvandoGasto,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                if (salvandoGasto) {
                    "Salvando..."
                } else {
                    "Adicionar gasto"
                }
            )
        }
    }
}

@Composable
fun CotacaoDolarCard(
    valorAtual: String,
    moedaAtual: String,
    onAplicarConversao: (String, String) -> Unit
) {
    var conversorAberto by rememberSaveable {
        mutableStateOf(false)
    }

    var carregando by remember {
        mutableStateOf(false)
    }

    var cotacao by remember {
        mutableStateOf<Double?>(null)
    }

    var mensagemErro by remember {
        mutableStateOf<String?>(null)
    }

    var valorDigitado by rememberSaveable {
        mutableStateOf("")
    }

    // false = Real para Dólar | true = Dólar para Real
    var converterDeDolar by rememberSaveable {
        mutableStateOf(false)
    }

    val coroutineScope = rememberCoroutineScope()

    suspend fun atualizarCotacao() {
        carregando = true
        mensagemErro = null

        try {
            cotacao = withContext(Dispatchers.IO) {
                buscarCotacaoDolar()
            }
        } catch (erro: Exception) {
            mensagemErro =
                "Não foi possível buscar a cotação. Verifique sua conexão."
        } finally {
            carregando = false
        }
    }

    LaunchedEffect(conversorAberto) {
        if (conversorAberto && cotacao == null) {
            atualizarCotacao()
        }
    }

    // Preenche o conversor com o valor do gasto quando as moedas
    // de origem forem compatíveis.
    LaunchedEffect(conversorAberto, moedaAtual) {
        if (conversorAberto && valorDigitado.isBlank()) {
            val moedaDeOrigem = if (converterDeDolar) "USD" else "BRL"

            if (moedaAtual == moedaDeOrigem) {
                valorDigitado = valorAtual
            }
        }
    }

    val valor = valorDigitado
        .replace(",", ".")
        .toDoubleOrNull()

    val resultado = if (
        valor != null && valor > 0 && cotacao != null
    ) {
        if (converterDeDolar) {
            valor * cotacao!!
        } else {
            valor / cotacao!!
        }
    } else {
        null
    }

    val moedaResultado = if (converterDeDolar) "BRL" else "USD"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = "💱",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Dólar e conversor",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Consulte a cotação e converta moedas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = {
                    conversorAberto = !conversorAberto
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (conversorAberto) {
                        "Ocultar conversor ▲"
                    } else {
                        "Abrir cotação e conversor ▼"
                    }
                )
            }

            if (conversorAberto) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "COTAÇÃO ATUAL",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        if (carregando) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.height(22.dp),
                                    strokeWidth = 2.dp
                                )
                                Text("Buscando cotação...")
                            }
                        } else if (cotacao != null) {
                            Text(
                                text = formatarMoeda(cotacao!!),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Text(
                                text = "Valor de 1 dólar americano",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            Text(
                                text = "Cotação indisponível",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (mensagemErro != null) {
                    Text(
                        text = mensagemErro!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "Escolha a conversão",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            converterDeDolar = false
                            valorDigitado = if (moedaAtual == "BRL") {
                                valorAtual
                            } else {
                                ""
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !carregando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!converterDeDolar) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            contentColor = if (!converterDeDolar) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    ) {
                        Text("R$ → US$", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            converterDeDolar = true
                            valorDigitado = if (moedaAtual == "USD") {
                                valorAtual
                            } else {
                                ""
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !carregando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (converterDeDolar) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            contentColor = if (converterDeDolar) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    ) {
                        Text("US$ → R$", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = valorDigitado,
                    onValueChange = { novoValor ->
                        if (novoValor.all {
                                it.isDigit() || it == ',' || it == '.'
                            }) {
                            valorDigitado = novoValor
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            if (converterDeDolar) {
                                "Valor em dólares (US$)"
                            } else {
                                "Valor em reais (R$)"
                            }
                        )
                    },
                    placeholder = { Text("Digite o valor") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                if (resultado != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "RESULTADO",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Text(
                                text = if (converterDeDolar) {
                                    formatarMoeda(resultado)
                                } else {
                                    formatarDolar(resultado)
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Este botão aplica o resultado ao campo do gasto.
                    Button(
                        onClick = {
                            val valorFormatado = String.format(
                                Locale.US,
                                "%.2f",
                                resultado
                            )

                            onAplicarConversao(
                                valorFormatado,
                                moedaResultado
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (moedaResultado == "USD") {
                                "Usar esse valor em US$ no gasto"
                            } else {
                                "Usar esse valor em R$ no gasto"
                            }
                        )
                    }
                }

                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            atualizarCotacao()
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    enabled = !carregando
                ) {
                    Text("↻ Atualizar cotação")
                }

                Text(
                    text = "Cotação consultada pela internet. O valor pode variar durante o dia.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Consulta a cotação do dólar na AwesomeAPI.
private fun buscarCotacaoDolar(): Double {
    val url = URL(
        "https://economia.awesomeapi.com.br/json/last/USD-BRL"
    )

    val conexao = url.openConnection() as HttpURLConnection

    try {
        conexao.requestMethod = "GET"
        conexao.connectTimeout = 10000
        conexao.readTimeout = 10000

        val resposta = conexao.inputStream
            .bufferedReader()
            .use { it.readText() }

        val json = JSONObject(resposta)
        val dadosDolar = json.getJSONObject("USDBRL")

        return dadosDolar.getString("bid").toDouble()
    } finally {
        conexao.disconnect()
    }
}

// Salva a foto no armazenamento interno do aplicativo.
private fun salvarComprovante(
    context: Context,
    bitmap: Bitmap,
    gastoId: String
): String {
    val arquivo = File(
        context.filesDir,
        "comprovante_$gastoId.jpg"
    )

    FileOutputStream(arquivo).use { saida ->
        val salvo = bitmap.compress(
            Bitmap.CompressFormat.JPEG,
            90,
            saida
        )

        if (!salvo) {
            throw IllegalStateException(
                "Não foi possível salvar a imagem."
            )
        }
    }

    return arquivo.absolutePath
}

private fun formatarMoeda(valor: Double): String {
    return "R$ " + String.format(
        Locale("pt", "BR"),
        "%.2f",
        valor
    )
}

private fun formatarDolar(valor: Double): String {
    return "US$ " + String.format(
        Locale.US,
        "%.2f",
        valor
    )
}
