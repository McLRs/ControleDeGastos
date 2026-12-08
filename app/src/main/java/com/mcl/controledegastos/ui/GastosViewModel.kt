package com.mcl.controledegastos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mcl.controledegastos.data.GastoRepository
import com.mcl.controledegastos.model.CategoriaGasto
import com.mcl.controledegastos.model.FormaPagamento
import com.mcl.controledegastos.model.Gasto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

/** Situação da leitura dos gastos salvos. */
sealed interface Carregamento {
    data object Carregando : Carregamento
    data class Erro(val mensagem: String) : Carregamento
    data class Pronto(val gastos: List<Gasto>) : Carregamento
}

/** O que a tela de lista mostra no meio (abaixo do cabeçalho). */
sealed interface ConteudoLista {
    data object Carregando : ConteudoLista
    data class Erro(val mensagem: String) : ConteudoLista
    data object Vazio : ConteudoLista
    data class ComGastos(val gastos: List<Gasto>) : ConteudoLista
}

data class ListaUiState(
    val mes: YearMonth,
    val filtro: CategoriaGasto? = null,
    val totalDoMesEmCentavos: Long = 0,
    val conteudo: ConteudoLista = ConteudoLista.Carregando
)

data class TotalPorCategoria(val categoria: CategoriaGasto, val totalEmCentavos: Long)

/** O que a tela de resumo mostra. */
sealed interface ResumoUiState {
    data object Carregando : ResumoUiState
    data class Erro(val mensagem: String) : ResumoUiState
    data object Vazio : ResumoUiState
    data class Pronto(val totais: List<TotalPorCategoria>, val totalGeralEmCentavos: Long) : ResumoUiState
}

/** Situação de quando a pessoa aperta "Salvar" na tela de nova despesa. */
sealed interface EstadoSalvamento {
    data object Parado : EstadoSalvamento
    data object Salvando : EstadoSalvamento
    data object Salvo : EstadoSalvamento
    data class Erro(val mensagem: String) : EstadoSalvamento
}

/** Aviso rápido que aparece embaixo da tela (Snackbar). */
data class Aviso(val texto: String, val podeDesfazer: Boolean = false)

/**
 * Guarda o estado de todas as telas e recebe as ações do usuário.
 *
 * As telas só leem os StateFlow daqui e chamam as funções (avancarMes, excluir...).
 * Quem decide o que muda é o ViewModel, e quando o estado muda o Compose
 * redesenha a tela sozinho. Como o ViewModel sobrevive à rotação da tela,
 * nada é perdido quando o celular gira.
 */
class GastosViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = GastoRepository(application)

    private val _carregamento = MutableStateFlow<Carregamento>(Carregamento.Carregando)
    val carregamento: StateFlow<Carregamento> = _carregamento.asStateFlow()

    private val mesSelecionado = MutableStateFlow(YearMonth.now())
    private val filtro = MutableStateFlow<CategoriaGasto?>(null)

    private val _salvamento = MutableStateFlow<EstadoSalvamento>(EstadoSalvamento.Parado)
    val salvamento: StateFlow<EstadoSalvamento> = _salvamento.asStateFlow()

    private val _aviso = MutableStateFlow<Aviso?>(null)
    val aviso: StateFlow<Aviso?> = _aviso.asStateFlow()

    // Guarda o último gasto excluído pra dar pra desfazer
    private var ultimoExcluido: Gasto? = null

    val listaUiState: StateFlow<ListaUiState> =
        combine(_carregamento, mesSelecionado, filtro) { carregamento, mes, categoria ->
            montarLista(carregamento, mes, categoria)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ListaUiState(mes = YearMonth.now())
        )

    val resumoUiState: StateFlow<ResumoUiState> =
        combine(_carregamento, mesSelecionado) { carregamento, mes ->
            montarResumo(carregamento, mes)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResumoUiState.Carregando)

    /** Mês que está selecionado na lista (a tela de resumo usa o mesmo). */
    val mes: StateFlow<YearMonth> = mesSelecionado.asStateFlow()

    init {
        carregarGastos()
    }

    // ---------- Ações da tela de lista ----------

    fun carregarGastos() {
        viewModelScope.launch {
            _carregamento.value = Carregamento.Carregando
            _carregamento.value = try {
                Carregamento.Pronto(repositorio.carregar())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Mensagem genérica de propósito: não mostro nem logo o conteúdo do arquivo
                Carregamento.Erro("Não deu pra ler os gastos salvos. O arquivo pode estar corrompido.")
            }
        }
    }

    fun restaurarExemplos() {
        viewModelScope.launch {
            _carregamento.value = Carregamento.Carregando
            _carregamento.value = try {
                Carregamento.Pronto(repositorio.restaurarExemplos())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Carregamento.Erro("Não deu pra restaurar os dados de exemplo.")
            }
        }
    }

    fun voltarMes() {
        mesSelecionado.value = mesSelecionado.value.minusMonths(1)
    }

    fun avancarMes() {
        mesSelecionado.value = mesSelecionado.value.plusMonths(1)
    }

    /** Tocar no chip que já está marcado tira o filtro. */
    fun escolherFiltro(categoria: CategoriaGasto?) {
        filtro.value = if (filtro.value == categoria) null else categoria
    }

    // ---------- Nova despesa ----------

    /**
     * Cria o gasto (ou as parcelas, se for parcelado) e salva no arquivo.
     * [quantidadeParcelas] null quer dizer compra à vista.
     */
    fun adicionarGasto(
        descricao: String,
        valorTotalEmCentavos: Long,
        categoria: CategoriaGasto,
        formaPagamento: FormaPagamento,
        data: LocalDate,
        observacao: String?,
        quantidadeParcelas: Int?
    ) {
        val atual = (_carregamento.value as? Carregamento.Pronto)?.gastos
        if (atual == null) {
            _salvamento.value = EstadoSalvamento.Erro("Os gastos ainda não foram carregados.")
            return
        }
        if (_salvamento.value == EstadoSalvamento.Salvando) return

        val novos = gerarParcelas(
            descricao, valorTotalEmCentavos, categoria, formaPagamento, data, observacao, quantidadeParcelas
        )

        viewModelScope.launch {
            _salvamento.value = EstadoSalvamento.Salvando
            val listaNova = novos + atual
            try {
                repositorio.salvar(listaNova)
                _carregamento.value = Carregamento.Pronto(listaNova)
                // Mostra o mês do gasto novo, pra pessoa já ver ele na lista
                mesSelecionado.value = YearMonth.from(data)
                filtro.value = null
                _aviso.value = Aviso(
                    if (novos.size > 1) "Compra em ${novos.size}x adicionada" else "Gasto adicionado"
                )
                _salvamento.value = EstadoSalvamento.Salvo
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _salvamento.value = EstadoSalvamento.Erro("Não deu pra salvar. Tenta de novo.")
            }
        }
    }

    /** A tela chama isso depois de tratar o Salvo/Erro, pra não repetir o efeito. */
    fun salvamentoTratado() {
        _salvamento.value = EstadoSalvamento.Parado
    }

    // ---------- Excluir ----------

    fun excluir(gasto: Gasto) {
        val atual = (_carregamento.value as? Carregamento.Pronto)?.gastos ?: return
        val semOGasto = atual.filterNot { it.id == gasto.id }
        // Tira da tela na hora e salva em segundo plano
        _carregamento.value = Carregamento.Pronto(semOGasto)
        viewModelScope.launch {
            try {
                repositorio.salvar(semOGasto)
                ultimoExcluido = gasto
                _aviso.value = Aviso("Gasto excluído", podeDesfazer = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _carregamento.value = Carregamento.Pronto(atual) // volta como estava
                _aviso.value = Aviso("Não deu pra excluir o gasto.")
            }
        }
    }

    fun desfazerExclusao() {
        val gasto = ultimoExcluido ?: return
        ultimoExcluido = null
        val atual = (_carregamento.value as? Carregamento.Pronto)?.gastos ?: return
        val listaNova = listOf(gasto) + atual
        _carregamento.value = Carregamento.Pronto(listaNova)
        viewModelScope.launch {
            try {
                repositorio.salvar(listaNova)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _carregamento.value = Carregamento.Pronto(atual)
                _aviso.value = Aviso("Não deu pra desfazer.")
            }
        }
    }

    fun avisoMostrado() {
        _aviso.value = null
    }

    // ---------- Funções auxiliares ----------

    private fun montarLista(
        carregamento: Carregamento,
        mes: YearMonth,
        categoria: CategoriaGasto?
    ): ListaUiState = when (carregamento) {
        is Carregamento.Carregando ->
            ListaUiState(mes, categoria, conteudo = ConteudoLista.Carregando)

        is Carregamento.Erro ->
            ListaUiState(mes, categoria, conteudo = ConteudoLista.Erro(carregamento.mensagem))

        is Carregamento.Pronto -> {
            val doMes = carregamento.gastos.filter { YearMonth.from(it.data) == mes }
            val filtrados = doMes
                .filter { categoria == null || it.categoria == categoria }
                .sortedByDescending { it.data }
            ListaUiState(
                mes = mes,
                filtro = categoria,
                totalDoMesEmCentavos = filtrados.sumOf { it.valorEmCentavos },
                conteudo = if (filtrados.isEmpty()) ConteudoLista.Vazio else ConteudoLista.ComGastos(filtrados)
            )
        }
    }

    private fun montarResumo(carregamento: Carregamento, mes: YearMonth): ResumoUiState =
        when (carregamento) {
            is Carregamento.Carregando -> ResumoUiState.Carregando
            is Carregamento.Erro -> ResumoUiState.Erro(carregamento.mensagem)
            is Carregamento.Pronto -> {
                val doMes = carregamento.gastos.filter { YearMonth.from(it.data) == mes }
                if (doMes.isEmpty()) {
                    ResumoUiState.Vazio
                } else {
                    val totais = doMes
                        .groupBy { it.categoria }
                        .map { (categoria, gastos) -> TotalPorCategoria(categoria, gastos.sumOf { it.valorEmCentavos }) }
                        .sortedByDescending { it.totalEmCentavos }
                    ResumoUiState.Pronto(totais, doMes.sumOf { it.valorEmCentavos })
                }
            }
        }

    /**
     * Divide o valor total em parcelas iguais, uma por mês.
     * O resto da divisão vai pras primeiras parcelas pra não sumir nem sobrar centavo:
     * R$ 100,00 em 3x = 33,34 + 33,33 + 33,33.
     */
    private fun gerarParcelas(
        descricao: String,
        valorTotalEmCentavos: Long,
        categoria: CategoriaGasto,
        formaPagamento: FormaPagamento,
        data: LocalDate,
        observacao: String?,
        quantidadeParcelas: Int?
    ): List<Gasto> {
        val quantidade = quantidadeParcelas ?: 1
        val idDaCompra = UUID.randomUUID().toString()
        val valorBase = valorTotalEmCentavos / quantidade
        val resto = valorTotalEmCentavos % quantidade

        return (0 until quantidade).map { indice ->
            Gasto(
                id = "$idDaCompra-${indice + 1}",
                descricao = descricao,
                categoria = categoria,
                valorEmCentavos = valorBase + if (indice < resto) 1 else 0,
                data = data.plusMonths(indice.toLong()),
                formaPagamento = formaPagamento,
                observacao = observacao,
                parcelaAtual = if (quantidade > 1) indice + 1 else null,
                totalParcelas = if (quantidade > 1) quantidade else null
            )
        }
    }
}
