package com.mcl.controledegastos.ui.telas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mcl.controledegastos.R
import com.mcl.controledegastos.model.CategoriaGasto
import com.mcl.controledegastos.ui.ConteudoLista
import com.mcl.controledegastos.ui.GastosViewModel
import com.mcl.controledegastos.ui.ListaUiState
import com.mcl.controledegastos.ui.componentes.EstadoCarregando
import com.mcl.controledegastos.ui.componentes.EstadoErro
import com.mcl.controledegastos.ui.componentes.EstadoVazio
import com.mcl.controledegastos.ui.componentes.ItemGasto
import com.mcl.controledegastos.ui.tema.Verde
import com.mcl.controledegastos.ui.tema.VerdeEscuro
import com.mcl.controledegastos.util.emReais
import com.mcl.controledegastos.util.nomeDoMes

/** Tela 1: gastos do mês, com total, troca de mês e filtro por categoria. */
@Composable
fun ListaScreen(
    viewModel: GastosViewModel,
    aoAbrirGasto: (String) -> Unit,
    aoAdicionar: () -> Unit,
    aoAbrirResumo: () -> Unit
) {
    val estado by viewModel.listaUiState.collectAsStateWithLifecycle()
    val aviso by viewModel.aviso.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val estadoDaLista = rememberLazyListState()

    // Mostra o aviso (ex.: "Gasto excluído" com Desfazer) quando o ViewModel mandar um
    LaunchedEffect(aviso) {
        val atual = aviso ?: return@LaunchedEffect
        val resultado = snackbar.showSnackbar(
            message = atual.texto,
            actionLabel = if (atual.podeDesfazer) "Desfazer" else null,
            duration = SnackbarDuration.Short
        )
        if (resultado == SnackbarResult.ActionPerformed) viewModel.desfazerExclusao()
        viewModel.avisoMostrado()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            // Só deixa adicionar depois que os gastos carregaram
            if (estado.conteudo !is ConteudoLista.Carregando && estado.conteudo !is ConteudoLista.Erro) {
                ExtendedFloatingActionButton(
                    onClick = aoAdicionar,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Novo gasto") }
                )
            }
        }
    ) { espacos ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = espacos.calculateBottomPadding())
        ) {
            Cabecalho(
                estado = estado,
                aoVoltarMes = viewModel::voltarMes,
                aoAvancarMes = viewModel::avancarMes,
                aoAbrirResumo = aoAbrirResumo,
                aoRestaurar = viewModel::restaurarExemplos
            )
            FiltroCategorias(
                selecionada = estado.filtro,
                aoEscolher = viewModel::escolherFiltro
            )
            HorizontalDivider()

            when (val conteudo = estado.conteudo) {
                is ConteudoLista.Carregando -> EstadoCarregando("Carregando seus gastos...")

                is ConteudoLista.Erro -> EstadoErro(
                    mensagem = conteudo.mensagem,
                    aoTentarDeNovo = viewModel::carregarGastos,
                    aoRestaurar = viewModel::restaurarExemplos
                )

                is ConteudoLista.Vazio -> EstadoVazio(
                    titulo = "Nenhum gasto aqui",
                    texto = if (estado.filtro != null) {
                        "Não tem gasto de ${estado.filtro?.rotulo} em ${estado.mes.nomeDoMes()}."
                    } else {
                        "Você não registrou nada em ${estado.mes.nomeDoMes()}. Toque em \"Novo gasto\" pra adicionar."
                    }
                )

                is ConteudoLista.ComGastos -> {
                    // Quando o primeiro item muda (gasto novo, troca de mês ou de filtro),
                    // volta pro topo. Sem isso a LazyColumn fica "presa" no item que já
                    // estava aparecendo e o gasto novo fica escondido acima dele.
                    val primeiroId = conteudo.gastos.first().id
                    LaunchedEffect(primeiroId) {
                        estadoDaLista.scrollToItem(0)
                    }
                    LazyColumn(
                        state = estadoDaLista,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 88.dp) // espaço pro botão não cobrir o último item
                    ) {
                        items(conteudo.gastos, key = { it.id }) { gasto ->
                            ItemGasto(gasto = gasto, aoClicar = { aoAbrirGasto(gasto.id) })
                            HorizontalDivider(Modifier.padding(start = 72.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Cabecalho(
    estado: ListaUiState,
    aoVoltarMes: () -> Unit,
    aoAvancarMes: () -> Unit,
    aoAbrirResumo: () -> Unit,
    aoRestaurar: () -> Unit
) {
    var menuAberto by rememberSaveable { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(VerdeEscuro, Verde)))
    ) {
        // Logo da carteira bem clarinha no fundo, só de enfeite
        Image(
            painter = painterResource(R.drawable.ic_logo_carteira),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(120.dp)
                .alpha(0.12f)
        )

        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.foto_perfil),
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                )
                Text(
                    text = "Controle de Gastos",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                )
                IconButton(onClick = aoAbrirResumo) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Resumo do mês", tint = Color.White)
                }
                Box {
                    IconButton(onClick = { menuAberto = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Mais opções", tint = Color.White)
                    }
                    DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                        DropdownMenuItem(
                            text = { Text("Restaurar dados de exemplo") },
                            onClick = {
                                menuAberto = false
                                aoRestaurar()
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = aoVoltarMes) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mês anterior", tint = Color.White)
                }
                Text(
                    text = estado.mes.nomeDoMes(),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = aoAvancarMes) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Próximo mês", tint = Color.White)
                }
            }

            Text(
                text = if (estado.filtro == null) "Total do mês" else "Total em ${estado.filtro.rotulo}",
                color = Color(0xFFCDE8CF),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = estado.totalDoMesEmCentavos.emReais(),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Chips de categoria numa LazyRow (rola pro lado). "Todos" tira o filtro. */
@Composable
private fun FiltroCategorias(
    selecionada: CategoriaGasto?,
    aoEscolher: (CategoriaGasto?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selecionada == null,
                onClick = { aoEscolher(null) },
                label = { Text("Todos") }
            )
        }
        items(CategoriaGasto.entries) { categoria ->
            FilterChip(
                selected = selecionada == categoria,
                onClick = { aoEscolher(categoria) },
                label = { Text(categoria.rotulo) }
            )
        }
    }
}
