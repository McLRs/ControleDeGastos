package com.mcl.controledegastos

import com.mcl.controledegastos.data.GastosDeExemplo
import com.mcl.controledegastos.model.Gasto
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SerializacaoTest {

    private val serializador = ListSerializer(Gasto.serializer())

    @Test
    fun salvaELeOsMesmosGastos() {
        val gastos = GastosDeExemplo.criar()
        val texto = Json.encodeToString(serializador, gastos)
        val lidos = Json.decodeFromString(serializador, texto)
        assertEquals(gastos, lidos)
    }

    @Test
    fun dataViraTextoEOpcionalNuloNaoQuebra() {
        val texto = """[{"id":"1","descricao":"Pão","categoria":"ALIMENTACAO","valorEmCentavos":800,
            "data":"2026-12-01","formaPagamento":"PIX"}]"""
        val gasto = Json.decodeFromString(serializador, texto).first()
        assertEquals(null, gasto.observacao)
        assertEquals(null, gasto.textoParcela)
        assertTrue(Json.encodeToString(serializador, listOf(gasto)).contains("\"2026-12-01\""))
    }
}
