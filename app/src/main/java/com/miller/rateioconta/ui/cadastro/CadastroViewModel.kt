package com.miller.rateioconta.ui.cadastro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miller.rateioconta.R
import com.miller.rateioconta.data.RateioRepository
import com.miller.rateioconta.data.ResultadoCadastro
import com.miller.rateioconta.ui.Mensagem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CadastroUiState(
    val nome: String = "",
    val sugestoes: List<String> = emptyList(),
    val pessoas: List<String> = emptyList(),
    val mensagem: Mensagem? = null
)

class CadastroViewModel(
    private val repository: RateioRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(CadastroUiState())
    val uiState: StateFlow<CadastroUiState> = _uiState.asStateFlow()

    private var buscaSugestoes: Job? = null

    fun carregar() {
        viewModelScope.launch {
            val pessoas = withContext(io) { repository.listarPessoasParaRatear() }
            _uiState.update { it.copy(pessoas = pessoas) }
        }
    }

    fun alterarNome(nome: String) {
        _uiState.update { it.copy(nome = nome, mensagem = null) }
        buscaSugestoes?.cancel()
        buscaSugestoes = viewModelScope.launch {
            val sugestoes = withContext(io) { repository.sugerirNomes(nome) }
                .filterNot { it.equals(nome.trim(), ignoreCase = true) }
            _uiState.update { it.copy(sugestoes = sugestoes) }
        }
    }

    fun selecionarSugestao(nome: String) {
        buscaSugestoes?.cancel()
        _uiState.update { it.copy(nome = nome, sugestoes = emptyList(), mensagem = null) }
    }

    fun cadastrar() {
        buscaSugestoes?.cancel()
        val nome = _uiState.value.nome.trim()
        viewModelScope.launch {
            val resultado = withContext(io) { repository.cadastrarPessoa(nome) }
            val pessoas = withContext(io) { repository.listarPessoasParaRatear() }
            _uiState.update {
                when (resultado) {
                    ResultadoCadastro.CADASTRADA -> it.copy(
                        nome = "",
                        sugestoes = emptyList(),
                        pessoas = pessoas,
                        mensagem = Mensagem(R.string.cadastro_sucesso, listOf(nome))
                    )
                    ResultadoCadastro.JA_PARTICIPA -> it.copy(
                        sugestoes = emptyList(),
                        pessoas = pessoas,
                        mensagem = Mensagem(R.string.cadastro_duplicado, listOf(nome), erro = true)
                    )
                    ResultadoCadastro.NOME_INVALIDO -> it.copy(
                        mensagem = Mensagem(R.string.cadastro_nome_vazio, erro = true)
                    )
                }
            }
        }
    }
}
