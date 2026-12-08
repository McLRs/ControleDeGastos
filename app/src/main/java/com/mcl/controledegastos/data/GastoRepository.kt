package com.mcl.controledegastos.data

import android.content.Context
import com.mcl.controledegastos.model.Gasto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Lê e grava os gastos num arquivo JSON dentro do armazenamento interno do app
 * (files/gastos.json). Não precisa de internet nem de permissão nenhuma.
 *
 * Ler e escrever arquivo é operação de disco, que pode demorar, então tudo roda
 * em Dispatchers.IO (fora da thread principal) usando coroutines (suspend).
 */
class GastoRepository(context: Context) {

    private val arquivo = File(context.filesDir, "gastos.json")

    // Diz pro kotlinx.serialization que o arquivo guarda uma lista de Gasto
    private val serializador = ListSerializer(Gasto.serializer())

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true // se um dia o arquivo tiver campo a mais, não quebra
    }

    /**
     * Carrega os gastos salvos. Se ainda não existe arquivo (primeira vez que
     * o app abre), cria um com os gastos de exemplo.
     * Se o arquivo estiver corrompido, a exceção sobe pro ViewModel, que mostra a tela de erro.
     */
    suspend fun carregar(): List<Gasto> = withContext(Dispatchers.IO) {
        // Pequena espera de propósito, só pra dar pra ver o indicador de carregamento
        delay(700)
        if (!arquivo.exists()) {
            val exemplos = GastosDeExemplo.criar()
            gravar(exemplos)
            exemplos
        } else {
            json.decodeFromString(serializador, arquivo.readText())
        }
    }

    suspend fun salvar(gastos: List<Gasto>) = withContext(Dispatchers.IO) {
        gravar(gastos)
    }

    /** Apaga o que tinha e volta pros gastos de exemplo. */
    suspend fun restaurarExemplos(): List<Gasto> = withContext(Dispatchers.IO) {
        val exemplos = GastosDeExemplo.criar()
        gravar(exemplos)
        exemplos
    }

    private fun gravar(gastos: List<Gasto>) {
        // Escreve primeiro num arquivo temporário e depois troca, assim se o app
        // fechar no meio da gravação o arquivo principal não fica pela metade
        val temporario = File(arquivo.parentFile, "gastos.json.tmp")
        temporario.writeText(json.encodeToString(serializador, gastos))
        if (!temporario.renameTo(arquivo)) {
            arquivo.writeText(temporario.readText())
            temporario.delete()
        }
    }
}
