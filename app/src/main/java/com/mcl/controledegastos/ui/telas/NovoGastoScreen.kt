package com.mcl.controledegastos.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mcl.controledegastos.model.CategoriaGasto
import com.mcl.controledegastos.model.FormaPagamento
import com.mcl.controledegastos.ui.EstadoSalvamento
import com.mcl.controledegastos.ui.GastosViewModel
import com.mcl.controledegastos.util.emReais
import com.mcl.controledegastos.util.formatoData
import com.mcl.controledegastos.util.textoParaCentavos
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Tela 3: formulário pra cadastrar um gasto novo (à vista ou parcelado). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovoGastoScreen(
    viewModel: GastosViewModel,
    aoVoltar: () -> Unit
) {
    val salvamento by viewModel.salvamento.collectAsStateWithLifecycle()

    // Campos do formulário. rememberSaveable mantém o que foi digitado se a tela girar.
    var descricao by rememberSaveable { mutableStateOf("") }
    var valorTexto by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf(CategoriaGasto.ALIMENTACAO) }
    var formaPagamento by rememberSaveable { mutableStateOf(FormaPagamento.PIX) }
    var data by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var observacao by rememberSaveable { mutableStateOf("") }
    var parcelado by rememberSaveable { mutableStateOf(false) }
    var parcelasTexto by rememberSaveable { mutableStateOf("2") }
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }

    // Erros de validação (null = campo ok)
    var erroDescricao by rememberSaveable { mutableStateOf<String?>(null) }
    var erroValor by rememberSaveable { mutableStateOf<String?>(null) }
    var erroParcelas by rememberSaveable { mutableStateOf<String?>(null) }

    val salvando = salvamento is EstadoSalvamento.Salvando

    // Quando terminar de salvar, volta pra lista
    LaunchedEffect(salvamento) {
        if (salvamento is EstadoSalvamento.Salvo) {
            viewModel.salvamentoTratado()
            aoVoltar()
        }
    }

    fun salvar() {
        val centavos = textoParaCentavos(valorTexto)
        // toIntOrNull devolve null se não for número, aí cai no erro
        val parcelas: Int? = if (parcelado) parcelasTexto.trim().toIntOrNull() else null

        erroDescricao = if (descricao.isBlank()) "Escreva o que foi o gasto" else null
        erroValor = if (centavos == null) "Digite um valor maior que zero (ex.: 45,90)" else null
        erroParcelas = if (parcelado && (parcelas == null || parcelas !in 2..48)) "De 2 a 48 parcelas" else null

        if (erroDescricao != null || erroValor != null || erroParcelas != null || centavos == null) return

        viewModel.adicionarGasto(
            descricao = descricao.trim(),
            valorTotalEmCentavos = centavos,
            categoria = categoria,
            formaPagamento = formaPagamento,
            data = data,
            observacao = observacao.trim().ifBlank { null },
            quantidadeParcelas = parcelas
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Novo gasto") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { espacos ->
        Column(
            Modifier
                .padding(espacos)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = descricao,
                onValueChange = { descricao = it; erroDescricao = null },
                label = { Text("Descrição") },
                isError = erroDescricao != null,
                supportingText = { erroDescricao?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = valorTexto,
                onValueChange = { valorTexto = it; erroValor = null },
                label = { Text(if (parcelado) "Valor total da compra (R$)" else "Valor (R$)") },
                isError = erroValor != null,
                supportingText = { erroValor?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Categoria", style = MaterialTheme.typography.labelLarge)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(CategoriaGasto.entries) { opcao ->
                    FilterChip(
                        selected = categoria == opcao,
                        onClick = { categoria = opcao },
                        label = { Text(opcao.rotulo) }
                    )
                }
            }

            Text("Forma de pagamento", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FormaPagamento.entries) { opcao ->
                    FilterChip(
                        selected = formaPagamento == opcao,
                        onClick = { formaPagamento = opcao },
                        label = { Text(opcao.rotulo) }
                    )
                }
            }

            OutlinedButton(
                onClick = { mostrarCalendario = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Data: ${data.format(formatoData)}")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Compra parcelada?", modifier = Modifier.weight(1f))
                Switch(checked = parcelado, onCheckedChange = { parcelado = it; erroParcelas = null })
            }

            if (parcelado) {
                OutlinedTextField(
                    value = parcelasTexto,
                    onValueChange = { parcelasTexto = it.filter(Char::isDigit).take(2); erroParcelas = null },
                    label = { Text("Número de parcelas") },
                    isError = erroParcelas != null,
                    supportingText = {
                        val erro = erroParcelas
                        if (erro != null) {
                            Text(erro)
                        } else {
                            val total = textoParaCentavos(valorTexto)
                            val qtd = parcelasTexto.toIntOrNull()
                            if (total != null && qtd != null && qtd > 1) {
                                Text("Fica ${qtd}x de mais ou menos ${(total / qtd).emReais()}, uma por mês")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = observacao,
                onValueChange = { observacao = it },
                label = { Text("Observação (opcional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            val erroSalvar = (salvamento as? EstadoSalvamento.Erro)?.mensagem
            if (erroSalvar != null) {
                Text(erroSalvar, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = { salvar() },
                enabled = !salvando,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (salvando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("Salvando...")
                } else {
                    Text("Salvar")
                }
            }
        }
    }

    if (mostrarCalendario) {
        // O DatePicker trabalha com milissegundos em UTC, por isso a conversão com ZoneOffset.UTC
        val estadoCalendario = rememberDatePickerState(
            initialSelectedDateMillis = data.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoCalendario.selectedDateMillis?.let { millis ->
                        data = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    mostrarCalendario = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estadoCalendario)
        }
    }
}
