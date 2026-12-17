package com.miller.rateioconta.ui.componentes

import org.junit.Assert.assertEquals
import org.junit.Test

class IniciaisTest {

    @Test
    fun usaPrimeiroEUltimoNome() = assertEquals("JP", iniciais("José da Silva Pereira"))

    @Test
    fun nomeUnicoUsaUmaLetra() = assertEquals("M", iniciais("maria"))

    @Test
    fun ignoraEspacosExtras() = assertEquals("PL", iniciais("  Pedro   Lima "))

    @Test
    fun nomeVazioViraInterrogacao() = assertEquals("?", iniciais("   "))
}
