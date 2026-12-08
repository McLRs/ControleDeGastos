package com.mcl.controledegastos

import com.mcl.controledegastos.util.textoParaCentavos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatadoresTest {

    @Test
    fun aceitaVirgulaEPonto() {
        assertEquals(4590L, textoParaCentavos("45,90"))
        assertEquals(4590L, textoParaCentavos("45.90"))
        assertEquals(123456L, textoParaCentavos("1.234,56"))
        assertEquals(1000L, textoParaCentavos("R$ 10"))
    }

    @Test
    fun recusaValorInvalido() {
        assertNull(textoParaCentavos(""))
        assertNull(textoParaCentavos("abc"))
        assertNull(textoParaCentavos("0"))
        assertNull(textoParaCentavos("-5"))
    }
}
