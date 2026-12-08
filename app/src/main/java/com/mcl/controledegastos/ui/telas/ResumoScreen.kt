package com.mcl.controledegastos.ui.telas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mcl.controledegastos.ui.GastosViewModel
import com.mcl.controledegastos.ui.ResumoUiState
import com.mcl.controledegastos.ui.componentes.EstadoCarregando
import com.mcl.controledegastos.ui.componentes.EstadoErro
import com.mcl.controledegastos.ui.componentes.EstadoVazio
import com.mcl.controledegastos.ui.componentes.IconeCategoria
import com.mcl.controledegastos.ui.tema.cor
import com.mcl.controledegastos.util.emReais
import com.mcl.controledegastos.util.nomeDoMes

/** Tela 4: quanto foi gasto em cada categoria no mês escolhido na lista. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumoScreen(
    viewModel: GastosViewModel,
    aoVoltar: () -> Unit
) {
    val estado by viewModel.resumoUiState.collectAsStateWithLifecycle()
    val mes by viewModel.mes.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resumo de ${mes.nomeDoMes()}") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { espacos ->
        val modifier = Modifier.padding(espacos)
        when (val atual = estado) {
            is ResumoUiState.Carregando -> EstadoCarregando("Calculando...", modifier)
            is ResumoUiState.Erro -> EstadoErro(atual.mensagem, viewModel::carregarGastos, modifier)
            is ResumoUiState.Vazio -> EstadoVazio(
                titulo = "Nada pra resumir",
                texto = "Não tem gasto em ${mes.nomeDoMes()}.",
                modifier = modifier
            )
            is ResumoUiState.Pronto -> LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    Text("Total do mês", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        atual.totalGeralEmCentavos.emReais(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                }
                items(atual.totais, key = { it.categoria.name }) { linha ->
                    val fracao = linha.totalEmCentavos.toFloat() / atual.totalGeralEmCentavos
                    Card(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconeCategoria(linha.categoria)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row {
                                    Text(linha.categoria.rotulo, modifier = Modifier.weight(1f))
                                    Text(linha.totalEmCentavos.emReais(), fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { fracao },
                                    color = linha.categoria.cor(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    "${(fracao * 100).toInt()}% do mês",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
