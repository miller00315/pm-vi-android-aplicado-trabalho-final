package com.miller.rateioconta.domain

import com.miller.rateioconta.model.Despesa
import com.miller.rateioconta.model.ValorPorPessoa

object CalculadoraRateio {

    /**
     * Divide as despesas compartilhadas igualmente entre [pessoas] e soma a cada pessoa as suas
     * despesas específicas. Os centavos que sobram da divisão vão, um a um, para as primeiras
     * pessoas da lista, de modo que a soma dos valores é sempre igual ao total das despesas.
     */
    fun calcular(pessoas: List<String>, despesas: List<Despesa>): List<ValorPorPessoa> {
        if (pessoas.isEmpty()) return emptyList()

        val totalCompartilhado = despesas.filter { it.compartilhada }.sumOf { it.valorCentavos }
        val parteBase = totalCompartilhado / pessoas.size
        val sobra = totalCompartilhado % pessoas.size

        val especificas = despesas
            .filter { !it.compartilhada && it.pessoa != null }
            .groupBy { it.pessoa!!.lowercase() }
            .mapValues { (_, lista) -> lista.sumOf { it.valorCentavos } }

        return pessoas.mapIndexed { indice, nome ->
            val parteCompartilhada = parteBase + if (indice < sobra) 1 else 0
            ValorPorPessoa(nome, parteCompartilhada + (especificas[nome.lowercase()] ?: 0L))
        }
    }
}
