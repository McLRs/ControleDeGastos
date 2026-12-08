package com.mcl.controledegastos.ui.navegacao

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.mcl.controledegastos.ui.GastosViewModel
import com.mcl.controledegastos.ui.telas.DetalheScreen
import com.mcl.controledegastos.ui.telas.ListaScreen
import com.mcl.controledegastos.ui.telas.NovoGastoScreen
import com.mcl.controledegastos.ui.telas.ResumoScreen

/**
 * Navegação do app com Navigation 3.
 *
 * Um único ViewModel é criado aqui (preso à MainActivity) e passado pras telas,
 * assim todas enxergam a mesma lista de gastos.
 */
@Composable
fun Navegacao(viewModel: GastosViewModel = viewModel()) {
    val pilha = rememberNavBackStack(TelaLista)

    fun voltar() {
        if (pilha.size > 1) pilha.removeLastOrNull()
    }

    NavDisplay(
        backStack = pilha,
        onBack = { voltar() },
        entryProvider = entryProvider {
            entry<TelaLista> {
                ListaScreen(
                    viewModel = viewModel,
                    aoAbrirGasto = { id -> pilha.add(TelaDetalhe(id)) },
                    aoAdicionar = { pilha.add(TelaNovoGasto) },
                    aoAbrirResumo = { pilha.add(TelaResumo) }
                )
            }
            entry<TelaDetalhe> { chave ->
                DetalheScreen(
                    gastoId = chave.gastoId,
                    viewModel = viewModel,
                    aoVoltar = { voltar() }
                )
            }
            entry<TelaNovoGasto> {
                NovoGastoScreen(
                    viewModel = viewModel,
                    aoVoltar = { voltar() }
                )
            }
            entry<TelaResumo> {
                ResumoScreen(
                    viewModel = viewModel,
                    aoVoltar = { voltar() }
                )
            }
        }
    )
}
