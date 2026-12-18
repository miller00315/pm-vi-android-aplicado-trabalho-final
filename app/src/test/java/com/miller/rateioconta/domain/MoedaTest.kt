package com.miller.rateioconta.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class MoedaTest {

    private val brasil = Locale.forLanguageTag("pt-BR")
    private val eua = Locale.forLanguageTag("en-US")
    private val espanha = Locale.forLanguageTag("es-ES")

    /** O Java e o Android usam espaços inseparáveis na moeda; aqui comparamos só o conteúdo. */
    private fun formatar(centavos: Long, local: Locale) =
        Moeda.formatar(centavos, local).replace('\u00A0', ' ').replace('\u202F', ' ')

    @Test
    fun formatar_usaMoedaEPontuacaoDoBrasil() {
        assertEquals("R$ 20,00", formatar(2000, brasil))
        assertEquals("R$ 0,05", formatar(5, brasil))
        assertEquals("R$ 12.345,67", formatar(1234567, brasil))
    }

    @Test
    fun formatar_usaMoedaEPontuacaoDosEua() {
        assertEquals("$20.00", formatar(2000, eua))
        assertEquals("$0.05", formatar(5, eua))
        assertEquals("$12,345.67", formatar(1234567, eua))
    }

    @Test
    fun formatar_usaMoedaEPontuacaoDaEspanha() {
        assertEquals("20,00 €", formatar(2000, espanha))
        assertEquals("12.345,67 €", formatar(1234567, espanha))
    }

    @Test
    fun formatar_semPaisUsaReal() {
        assertEquals("R$", Moeda.simbolo(Locale.forLanguageTag("pt")))
        assertTrue(Moeda.formatar(2000, Locale.ENGLISH).contains("R$"))
    }

    @Test
    fun formatar_nuncaArredondaCentavos() {
        // Cada centavo aparece exatamente: nada de 0,995 virar 1,00 ou de 0,01 sumir.
        assertEquals("R$ 0,01", formatar(1, brasil))
        assertEquals("R$ 0,99", formatar(99, brasil))
        assertEquals("$0.01", formatar(1, eua))
        assertEquals("R$ 33,33", formatar(3333, brasil))
        assertEquals("R$ 33,34", formatar(3334, brasil))
        assertEquals("R$ 92.233.720.368.547.758,07", formatar(Long.MAX_VALUE, brasil))
    }

    @Test
    fun simbolo_indicaPosicaoConformeOPais() {
        assertEquals("R$", Moeda.simbolo(brasil))
        assertEquals("$", Moeda.simbolo(eua))
        assertEquals("€", Moeda.simbolo(espanha))
        assertTrue(Moeda.simboloAntesDoValor(brasil))
        assertTrue(Moeda.simboloAntesDoValor(eua))
        assertFalse(Moeda.simboloAntesDoValor(espanha))
    }

    @Test
    fun paraCentavos_brasilAceitaVirgulaDecimalEPontoDeMilhar() {
        assertEquals(4500L, Moeda.paraCentavos("45", brasil))
        assertEquals(4550L, Moeda.paraCentavos("45,5", brasil))
        assertEquals(10L, Moeda.paraCentavos("0,10", brasil))
        assertEquals(123456L, Moeda.paraCentavos("1.234,56", brasil))
        assertEquals(123400L, Moeda.paraCentavos("1.234", brasil))
        assertEquals(123456L, Moeda.paraCentavos("R$ 1.234,56", brasil))
    }

    @Test
    fun paraCentavos_euaAceitaPontoDecimalEVirgulaDeMilhar() {
        assertEquals(4550L, Moeda.paraCentavos("45.5", eua))
        assertEquals(123456L, Moeda.paraCentavos("1,234.56", eua))
        assertEquals(123400L, Moeda.paraCentavos("1,234", eua))
        assertEquals(123456L, Moeda.paraCentavos("$1,234.56", eua))
    }

    @Test
    fun paraCentavos_espanhaAceitaVirgulaDecimalESimboloNoFim() {
        assertEquals(4550L, Moeda.paraCentavos("45,50", espanha))
        assertEquals(123456L, Moeda.paraCentavos("1.234,56 €", espanha))
    }

    @Test
    fun paraCentavos_aceitaOSeparadorDoTecladoNumerico() {
        // Alguns teclados numéricos só têm ponto (ou só vírgula), seja qual for o idioma.
        assertEquals(4550L, Moeda.paraCentavos("45.50", brasil))
        assertEquals(4550L, Moeda.paraCentavos("45,50", eua))
    }

    @Test
    fun paraCentavos_recusaMaisDeDuasCasasEmVezDeArredondar() {
        assertNull(Moeda.paraCentavos("10,555", brasil))
        assertNull(Moeda.paraCentavos("10.555", eua))
        assertNull(Moeda.paraCentavos("0,001", brasil))
    }

    @Test
    fun paraCentavos_rejeitaTextoInvalido() {
        listOf(brasil, eua, espanha).forEach { local ->
            assertNull(Moeda.paraCentavos("", local))
            assertNull(Moeda.paraCentavos("   ", local))
            assertNull(Moeda.paraCentavos("abc", local))
            assertNull(Moeda.paraCentavos("-10", local))
            assertNull(Moeda.paraCentavos("10,", local))
            assertNull(Moeda.paraCentavos("1.2.3", local))
            assertNull(Moeda.paraCentavos("99999999999999999999", local))
        }
    }

    @Test
    fun formatarEConverter_saoInversos() {
        listOf(brasil, eua, espanha).forEach { local ->
            listOf(1L, 99L, 100L, 4550L, 123456L, 1234567L).forEach { centavos ->
                assertEquals(centavos, Moeda.paraCentavos(Moeda.formatar(centavos, local), local))
            }
        }
    }
}
