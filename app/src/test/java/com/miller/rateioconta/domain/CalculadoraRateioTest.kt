package com.miller.rateioconta.domain

import com.miller.rateioconta.model.Despesa
import com.miller.rateioconta.model.ValorPorPessoa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraRateioTest {

    private var proximoId = 1L

    private fun compartilhada(centavos: Long) = Despesa(proximoId++, centavos, true, null)
    private fun especifica(centavos: Long, pessoa: String) = Despesa(proximoId++, centavos, false, pessoa)

    @Test
    fun exemploDoEnunciado_joseDevePagarSuaBebida() {
        val pessoas = listOf("Maria da Silva", "José Pereira", "Pedro Lima")
        val despesas = listOf(
            compartilhada(4500),
            compartilhada(1500),
            especifica(1000, "José Pereira")
        )

        val resultado = CalculadoraRateio.calcular(pessoas, despesas)

        assertEquals(
            listOf(
                ValorPorPessoa("Maria da Silva", 2000),
                ValorPorPessoa("José Pereira", 3000),
                ValorPorPessoa("Pedro Lima", 2000)
            ),
            resultado
        )
    }

    @Test
    fun todasCompartilhadas_divideIgualmente() {
        val resultado = CalculadoraRateio.calcular(
            listOf("A", "B", "C", "D"),
            listOf(compartilhada(10000), compartilhada(2000))
        )

        assertTrue(resultado.all { it.valorCentavos == 3000L })
    }

    @Test
    fun divisaoNaoExata_somaDosValoresIgualAoTotal() {
        val resultado = CalculadoraRateio.calcular(listOf("A", "B", "C"), listOf(compartilhada(10000)))

        assertEquals(listOf(3334L, 3333L, 3333L), resultado.map { it.valorCentavos })
        assertEquals(10000L, resultado.sumOf { it.valorCentavos })
    }

    @Test
    fun semPessoas_retornaListaVazia() {
        assertTrue(CalculadoraRateio.calcular(emptyList(), listOf(compartilhada(1000))).isEmpty())
    }

    @Test
    fun semDespesas_todosPagamZero() {
        val resultado = CalculadoraRateio.calcular(listOf("A", "B"), emptyList())

        assertEquals(listOf(0L, 0L), resultado.map { it.valorCentavos })
    }

    @Test
    fun apenasDespesasEspecificas_cadaUmPagaSoASua() {
        val resultado = CalculadoraRateio.calcular(
            listOf("Ana", "Bia"),
            listOf(especifica(800, "Ana"), especifica(1200, "Ana"), especifica(500, "Bia"))
        )

        assertEquals(listOf(2000L, 500L), resultado.map { it.valorCentavos })
    }

    @Test
    fun despesaEspecifica_associaNomeSemDiferenciarMaiusculas() {
        val resultado = CalculadoraRateio.calcular(listOf("Maria"), listOf(especifica(700, "maria")))

        assertEquals(700L, resultado.single().valorCentavos)
    }
}
