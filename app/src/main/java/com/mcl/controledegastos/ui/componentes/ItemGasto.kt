package com.mcl.controledegastos.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mcl.controledegastos.model.CategoriaGasto
import com.mcl.controledegastos.model.Gasto
import com.mcl.controledegastos.ui.tema.VermelhoGasto
import com.mcl.controledegastos.ui.tema.cor
import com.mcl.controledegastos.util.emReais
import com.mcl.controledegastos.util.formatoData

/** Bolinha colorida com a primeira letra da categoria. */
@Composable
fun IconeCategoria(categoria: CategoriaGasto, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(categoria.cor()),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = categoria.rotulo.take(1),
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Uma linha da lista de gastos. */
@Composable
fun ItemGasto(gasto: Gasto, aoClicar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = aoClicar)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconeCategoria(gasto.categoria)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = gasto.descricao,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val detalhes = listOfNotNull(
                gasto.categoria.rotulo,
                gasto.data.format(formatoData),
                gasto.textoParcela
            ).joinToString(" • ")
            Text(
                text = detalhes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = gasto.valorEmCentavos.emReais(),
            color = VermelhoGasto,
            fontWeight = FontWeight.SemiBold
        )
    }
}
