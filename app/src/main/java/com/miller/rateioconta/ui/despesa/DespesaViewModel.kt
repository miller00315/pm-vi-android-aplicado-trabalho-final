package com.miller.rateioconta.ui.despesa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miller.rateioconta.R
import com.miller.rateioconta.data.RateioRepository
import com.miller.rateioconta.domain.Moeda
import com.miller.rateioconta.model.Despesa
import com.miller.rateioconta.ui.Mensagem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class DespesaUiState(
    val valor: String = "",
    val compartilhada: Boolean = true,
    val pessoas: List<String> = emptyList(),
    val quemPaga: String? = null,
    val despesas: List<Despesa> = emptyList(),
    val mensagem: Mensagem? = null
) {
    /** Soma de todas as despesas lançadas, em centavos. */
    val totalCentavos: Long get() = despesas.sumOf { it.valorCentavos }
}

class DespesaViewModel(
    private val repository: RateioRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val localidade: () -> Locale = { Locale.getDefault() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(DespesaUiState())
    val uiState: StateFlow<DespesaUiState> = _uiState.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            val pessoas = withContext(io) { repository.listarPessoasParaRatear() }
            val despesas = withContext(io) { repository.listarDespesas() }
            _uiState.update {
                it.copy(
                    pessoas = pessoas,
                    despesas = despesas,
                    quemPaga = it.quemPaga?.takeIf { atual -> atual in pessoas } ?: pessoas.firstOrNull()
                )
            }
        }
    }

    fun alterarValor(valor: String) = _uiState.update { it.copy(valor = valor, mensagem = null) }

    fun alterarCompartilhada(compartilhada: Boolean) =
        _uiState.update { it.copy(compartilhada = compartilhada, mensagem = null) }

    fun selecionarQuemPaga(pessoa: String) = _uiState.update { it.copy(quemPaga = pessoa, mensagem = null) }

    fun adicionar() {
        val state = _uiState.value
        val centavos = Moeda.paraCentavos(state.valor, localidade())
        val erro = when {
            centavos == null || centavos <= 0 -> R.string.despesa_valor_invalido
            !state.compartilhada && state.pessoas.isEmpty() -> R.string.despesa_sem_pessoas
            !state.compartilhada && state.quemPaga == null -> R.string.despesa_sem_pagante
            else -> null
        }
        if (erro != null) {
            _uiState.update { it.copy(mensagem = Mensagem(erro, erro = true)) }
            return
        }

        viewModelScope.launch {
            val despesas = withContext(io) {
                repository.adicionarDespesa(
                    valorCentavos = centavos!!,
                    compartilhada = state.compartilhada,
                    pessoa = if (state.compartilhada) null else state.quemPaga
                )
                repository.listarDespesas()
            }
            _uiState.update {
                it.copy(valor = "", despesas = despesas, mensagem = Mensagem(R.string.despesa_sucesso))
            }
        }
    }

    fun remover(id: Long) {
        viewModelScope.launch {
            val despesas = withContext(io) {
                repository.removerDespesa(id)
                repository.listarDespesas()
            }
            _uiState.update { it.copy(despesas = despesas, mensagem = null) }
        }
    }
}
