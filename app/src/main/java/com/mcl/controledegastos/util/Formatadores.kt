package com.mcl.controledegastos.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val brasil: Locale = Locale.forLanguageTag("pt-BR")

/** 4590 -> "R$ 45,90" */
fun Long.emReais(): String = NumberFormat.getCurrencyInstance(brasil).format(this / 100.0)

val formatoData: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", brasil)

/** YearMonth(2026, 12) -> "Dezembro de 2026" */
fun YearMonth.nomeDoMes(): String =
    format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", brasil))
        .replaceFirstChar { it.uppercase() }

/**
 * Converte o que a pessoa digitou no campo de valor pra centavos.
 * Aceita "45,90", "45.90" e "1.234,56". Retorna null se não for um valor válido
 * (vazio, letras, zero ou negativo).
 */
fun textoParaCentavos(texto: String): Long? {
    val limpo = texto.trim().replace("R$", "").replace(" ", "")
    if (limpo.isEmpty()) return null
    // Com vírgula, o ponto é separador de milhar ("1.234,56"); sem vírgula, o ponto é decimal
    val normalizado = if (limpo.contains(',')) limpo.replace(".", "").replace(',', '.') else limpo
    val valor = normalizado.toBigDecimalOrNull() ?: return null
    if (valor <= BigDecimal.ZERO) return null
    return try {
        valor.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
    } catch (e: ArithmeticException) {
        null // número grande demais
    }
}
