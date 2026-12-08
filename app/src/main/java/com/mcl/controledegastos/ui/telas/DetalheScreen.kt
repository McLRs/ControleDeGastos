package com.mcl.controledegastos.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mcl.controledegastos.model.Gasto
import com.mcl.controledegastos.ui.Carregamento
import com.mcl.controledegastos.ui.GastosViewModel
import com.mcl.controledegastos.ui.componentes.EstadoCarregando
import com.mcl.controledegastos.ui.componentes.EstadoErro
import com.mcl.controledegastos.ui.componentes.EstadoVazio
import com.mcl.controledegastos.ui.componentes.IconeCategoria
import com.mcl.controledegastos.ui.tema.VermelhoGasto
import com.mcl.controledegastos.util.emReais
import com.mcl.controledegastos.util.formatoData

/** Tela 2: detalhe de um gasto, com o botão de excluir. Recebe só o id pela navegação. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalheScreen(
    gastoId: String,
    viewModel: GastosViewModel,
    aoVoltar: () -> Unit
) {
    val carregamento by viewModel.carregamento.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhe do gasto") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { espacos ->
        val modifier = Modifier.padding(espacos)
        when (val atual = carregamento) {
            is Carregamento.Carregando -> EstadoCarregando("Carregando...", modifier)
            is Carregamento.Erro -> EstadoErro(atual.mensagem, viewModel::carregarGastos, modifier)
            is Carregamento.Pronto -> {
                // find pode não achar nada (ex.: o gasto acabou de ser excluído), por isso Gasto?
                val gasto: Gasto? = atual.gastos.find { it.id == gastoId }
                if (gasto == null) {
                    EstadoVazio(
                        titulo = "Gasto não encontrado",
                        texto = "Esse gasto não existe mais. Volte pra lista.",
                        modifier = modifier
                    )
                } else {
                    ConteudoDetalhe(
                        gasto = gasto,
                        aoExcluir = {
                            viewModel.excluir(gasto)
                            aoVoltar()
                        },
                        modifier = modifier
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoDetalhe(
    gasto: Gasto,
    aoExcluir: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmandoExclusao by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconeCategoria(gasto.categoria)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(gasto.descricao, style = MaterialTheme.typography.titleLarge)
                Text(
                    gasto.valorEmCentavos.emReais(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = VermelhoGasto,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LinhaInfo("Categoria", gasto.categoria.rotulo)
                HorizontalDivider()
                LinhaInfo("Data", gasto.data.format(formatoData))
                HorizontalDivider()
                LinhaInfo("Pagamento", gasto.formaPagamento.rotulo)
                // Parcela e observação são opcionais: só aparecem se existirem
                gasto.textoParcela?.let {
                    HorizontalDivider()
                    LinhaInfo("Parcela", it)
                }
                HorizontalDivider()
                LinhaInfo("Observação", gasto.observacao ?: "Sem observação")
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = { confirmandoExclusao = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = VermelhoGasto)
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Excluir gasto")
        }

        if (gasto.parcelado) {
            Text(
                "Só esta parcela vai ser excluída.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }

    if (confirmandoExclusao) {
        AlertDialog(
            onDismissRequest = { confirmandoExclusao = false },
            title = { Text("Excluir gasto?") },
            text = { Text("\"${gasto.descricao}\" vai sair da sua lista.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmandoExclusao = false
                    aoExcluir()
                }) { Text("Excluir", color = VermelhoGasto) }
            },
            dismissButton = {
                TextButton(onClick = { confirmandoExclusao = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun LinhaInfo(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            rotulo,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(110.dp)
        )
        Text(valor, modifier = Modifier.weight(1f))
    }
}
