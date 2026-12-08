package com.mcl.controledegastos.ui.navegacao

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Cada tela do app é uma "chave" (NavKey). A pilha de navegação é só uma lista
// dessas chaves: abrir uma tela = adicionar no fim, voltar = tirar a última.
// Elas são @Serializable pra pilha ser salva quando o Android recria a Activity.

@Serializable
data object TelaLista : NavKey

@Serializable
data class TelaDetalhe(val gastoId: String) : NavKey

@Serializable
data object TelaNovoGasto : NavKey

@Serializable
data object TelaResumo : NavKey
