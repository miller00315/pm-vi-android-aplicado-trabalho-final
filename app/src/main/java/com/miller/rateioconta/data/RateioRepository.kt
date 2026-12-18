package com.miller.rateioconta.data

import com.miller.rateioconta.model.Despesa

enum class ResultadoCadastro { CADASTRADA, JA_PARTICIPA, NOME_INVALIDO }

/**
 * Fonte de dados do rateio. Os ViewModels dependem só deste contrato, e não do SQLite, o que
 * permite testá-los com uma implementação em memória.
 */
interface RateioRepository {

    /** Grava o nome no histórico (sugestões) e entre os participantes do rateio atual. */
    fun cadastrarPessoa(nome: String): ResultadoCadastro

    /** Nomes do histórico que começam com [prefixo], sem diferenciar maiúsculas. */
    fun sugerirNomes(prefixo: String, limite: Int = 5): List<String>

    /** Participantes do rateio atual, na ordem de cadastro. */
    fun listarPessoasParaRatear(): List<String>

    /** Grava a despesa e devolve o seu identificador. */
    fun adicionarDespesa(valorCentavos: Long, compartilhada: Boolean, pessoa: String?): Long

    /** Despesas do rateio atual, na ordem de lançamento. */
    fun listarDespesas(): List<Despesa>

    fun removerDespesa(id: Long)

    /** Apaga participantes e despesas do rateio atual, mantendo o histórico de nomes. */
    fun iniciarNovoRateio()
}
