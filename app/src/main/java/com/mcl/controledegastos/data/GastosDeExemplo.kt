package com.mcl.controledegastos.data

import com.mcl.controledegastos.model.CategoriaGasto
import com.mcl.controledegastos.model.FormaPagamento
import com.mcl.controledegastos.model.Gasto
import java.time.LocalDate

/**
 * Gastos de exemplo (mock) que aparecem na primeira vez que o app abre.
 * As datas são calculadas a partir de hoje, assim sempre tem gasto no mês atual
 * não importa o dia em que o app for testado.
 */
object GastosDeExemplo {

    fun criar(hoje: LocalDate = LocalDate.now()): List<Gasto> {
        // Volta N dias sem sair do mês atual. No começo do mês o resto da divisão
        // espalha os gastos entre o dia 1 e hoje, em vez de juntar tudo no dia 1.
        fun dia(diasAtras: Long): LocalDate = hoje.minusDays(diasAtras % hoje.dayOfMonth)

        return listOf(
            Gasto("ex-1", "Almoço no restaurante", CategoriaGasto.ALIMENTACAO, 4590, dia(0), FormaPagamento.CARTAO_DEBITO),
            Gasto("ex-2", "Uber pra faculdade", CategoriaGasto.TRANSPORTE, 1850, dia(1), FormaPagamento.PIX, observacao = "Tava chovendo"),
            Gasto("ex-3", "Cinema com os amigos", CategoriaGasto.LAZER, 6000, dia(2), FormaPagamento.CARTAO_CREDITO, observacao = "Filme + pipoca"),
            Gasto("ex-4", "Notebook", CategoriaGasto.OUTROS, 45000, dia(3), FormaPagamento.CARTAO_CREDITO, parcelaAtual = 2, totalParcelas = 3),
            Gasto("ex-5", "Consulta no dentista", CategoriaGasto.SAUDE, 15000, dia(5), FormaPagamento.DINHEIRO),
            Gasto("ex-6", "Mercado da semana", CategoriaGasto.ALIMENTACAO, 23075, dia(6), FormaPagamento.CARTAO_DEBITO),
            Gasto("ex-7", "Streaming", CategoriaGasto.LAZER, 3990, dia(10), FormaPagamento.CARTAO_CREDITO),
            Gasto("ex-8", "Gasolina", CategoriaGasto.TRANSPORTE, 12000, dia(12), FormaPagamento.DINHEIRO, observacao = "Tanque cheio"),
            Gasto("ex-9", "Farmácia", CategoriaGasto.SAUDE, 5430, dia(13), FormaPagamento.PIX),
            Gasto("ex-10", "Aluguel", CategoriaGasto.MORADIA, 120000, dia(15), FormaPagamento.PIX),
            Gasto("ex-11", "Internet", CategoriaGasto.MORADIA, 9990, dia(17), FormaPagamento.PIX)
        )
    }
}
