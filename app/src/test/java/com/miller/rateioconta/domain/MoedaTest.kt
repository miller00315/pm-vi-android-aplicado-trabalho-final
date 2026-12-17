package com.miller.rateioconta.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoedaTest {

    @Test
    fun formatar_usaPadraoBrasileiro() {
        assertEquals("R$ 20,00", Moeda.formatar(2000))
        assertEquals("R$ 0,05", Moeda.formatar(5))
        assertEquals("R$ 1.234,56", Moeda.formatar(123456))
    }

    @Test
    fun paraCentavos_aceitaVirgulaOuPonto() {
        assertEquals(4500L, Moeda.paraCentavos("45"))
        assertEquals(4550L, Moeda.paraCentavos("45,5"))
        assertEquals(4550L, Moeda.paraCentavos("45.50"))
        assertEquals(10L, Moeda.paraCentavos("0,10"))
    }

    @Test
    fun paraCentavos_aceitaSeparadorDeMilhar() {
        assertEquals(123456L, Moeda.paraCentavos("1.234,56"))
        assertEquals(123456L, Moeda.paraCentavos("1,234.56"))
        assertEquals(123456L, Moeda.paraCentavos("R$ 1.234,56"))
    }

    @Test
    fun paraCentavos_rejeitaTextoInvalido() {
        assertNull(Moeda.paraCentavos(""))
        assertNull(Moeda.paraCentavos("   "))
        assertNull(Moeda.paraCentavos("abc"))
        assertNull(Moeda.paraCentavos("-10"))
        assertNull(Moeda.paraCentavos("10,555"))
        assertNull(Moeda.paraCentavos("10,"))
    }
}
