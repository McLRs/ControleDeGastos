package com.mcl.controledegastos.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mcl.controledegastos.model.CategoriaGasto

val VerdeEscuro = Color(0xFF0F3D14)
val Verde = Color(0xFF1B5E20)
val VermelhoGasto = Color(0xFFC62828)

private val cores = lightColorScheme(
    primary = Verde,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = VerdeEscuro,
    secondaryContainer = Color(0xFFDCEDC8),
    onSecondaryContainer = VerdeEscuro,
    background = Color(0xFFF5F6F5),
    surface = Color.White,
    error = VermelhoGasto
)

@Composable
fun ControleDeGastosTema(conteudo: @Composable () -> Unit) {
    MaterialTheme(colorScheme = cores, content = conteudo)
}

/** Cor de cada categoria (usada na bolinha da lista e nas barras do resumo). */
fun CategoriaGasto.cor(): Color = when (this) {
    CategoriaGasto.ALIMENTACAO -> Color(0xFFEF6C00)
    CategoriaGasto.TRANSPORTE -> Color(0xFF1565C0)
    CategoriaGasto.MORADIA -> Color(0xFF6A1B9A)
    CategoriaGasto.LAZER -> Color(0xFF00838F)
    CategoriaGasto.SAUDE -> Color(0xFF2E7D32)
    CategoriaGasto.OUTROS -> Color(0xFF616161)
}
