package com.miller.rateioconta.data

import com.miller.rateioconta.model.Despesa

/** Repositório em memória com as mesmas regras do SQLite, para testar os ViewModels no JVM. */
class RateioRepositoryEmMemoria : RateioRepository {

    private val todasAsPessoas = mutableListOf<String>()
    private val pessoasParaRatear = mutableListOf<String>()
    private val despesas = mutableListOf<Despesa>()
    private var proximoId = 1L

    override fun cadastrarPessoa(nome: String): ResultadoCadastro {
        val limpo = nome.trim().replace(Regex("\\s+"), " ")
        if (limpo.isEmpty()) return ResultadoCadastro.NOME_INVALIDO
        if (todasAsPessoas.none { it.equals(limpo, ignoreCase = true) }) todasAsPessoas += limpo
        if (pessoasParaRatear.any { it.equals(limpo, ignoreCase = true) }) return ResultadoCadastro.JA_PARTICIPA
        pessoasParaRatear += limpo
        return ResultadoCadastro.CADASTRADA
    }

    override fun sugerirNomes(prefixo: String, limite: Int): List<String> {
        val termo = prefixo.trim()
        if (termo.isEmpty()) return emptyList()
        return todasAsPessoas
            .filter { it.startsWith(termo, ignoreCase = true) }
            .sortedWith(String.CASE_INSENSITIVE_ORDER)
            .take(limite)
    }

    override fun listarPessoasParaRatear(): List<String> = pessoasParaRatear.toList()

    override fun adicionarDespesa(valorCentavos: Long, compartilhada: Boolean, pessoa: String?): Long {
        require(valorCentavos > 0)
        require(compartilhada || !pessoa.isNullOrBlank())
        val id = proximoId++
        despesas += Despesa(id, valorCentavos, compartilhada, if (compartilhada) null else pessoa)
        return id
    }

    override fun listarDespesas(): List<Despesa> = despesas.toList()

    override fun removerDespesa(id: Long) {
        despesas.removeAll { it.id == id }
    }

    override fun iniciarNovoRateio() {
        despesas.clear()
        pessoasParaRatear.clear()
    }
}
