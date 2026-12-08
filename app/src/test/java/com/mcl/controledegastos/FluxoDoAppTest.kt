package com.mcl.controledegastos

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Abre o app de verdade (simulado pelo Robolectric) e passa pelas telas,
 * pra garantir que nada quebra na navegação.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FluxoDoAppTest {

    @get:Rule
    val regra = createAndroidComposeRule<MainActivity>()

    private fun esperarTexto(texto: String) {
        regra.waitUntilAtLeastOneExists(hasText(texto), timeoutMillis = 10_000)
    }

    @Test
    fun listaDetalheEVolta() {
        esperarTexto("Almoço no restaurante")
        regra.onNodeWithText("Almoço no restaurante").performClick()
        esperarTexto("Detalhe do gasto")
        regra.onNodeWithText("Excluir gasto").assertIsDisplayed()
        regra.onNodeWithContentDescription("Voltar").performClick()
        esperarTexto("Total do mês")
    }

    @Test
    fun cadastraGastoNovo() {
        esperarTexto("Almoço no restaurante")
        regra.onNodeWithText("Novo gasto", useUnmergedTree = true).performClick()
        esperarTexto("Descrição")
        regra.onNodeWithText("Descrição").performTextInput("Pastel da feira")
        regra.onNodeWithText("Valor (R$)").performTextInput("12,50")
        regra.onNodeWithText("Salvar").performScrollTo().performClick()
        esperarTexto("Pastel da feira")

        // Um segundo gasto no mesmo dia tem que aparecer no topo também
        regra.onNodeWithText("Novo gasto", useUnmergedTree = true).performClick()
        esperarTexto("Descrição")
        regra.onNodeWithText("Descrição").performTextInput("Boxe")
        regra.onNodeWithText("Valor (R$)").performTextInput("160")
        regra.onNodeWithText("Salvar").performScrollTo().performClick()
        esperarTexto("Boxe")
    }

    @Test
    fun validaCamposVazios() {
        esperarTexto("Almoço no restaurante")
        regra.onNodeWithText("Novo gasto", useUnmergedTree = true).performClick()
        esperarTexto("Salvar")
        regra.onNodeWithText("Salvar").performScrollTo().performClick()
        esperarTexto("Escreva o que foi o gasto")
    }

    @Test
    fun abreResumo() {
        esperarTexto("Almoço no restaurante")
        regra.onNodeWithContentDescription("Resumo do mês").performClick()
        esperarTexto("Total do mês")
        esperarTexto("Alimentação")
    }
}
