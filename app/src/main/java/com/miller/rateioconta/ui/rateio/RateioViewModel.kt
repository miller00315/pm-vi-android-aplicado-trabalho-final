package com.miller.rateioconta.ui.rateio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miller.rateioconta.data.RateioRepository
import com.miller.rateioconta.domain.CalculadoraRateio
import com.miller.rateioconta.model.ValorPorPessoa
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RateioUiState(
    val valores: List<ValorPorPessoa> = emptyList(),
    val totalCentavos: Long = 0
)

class RateioViewModel(
    private val repository: RateioRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(RateioUiState())
    val uiState: StateFlow<RateioUiState> = _uiState.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            val valores = withContext(io) {
                CalculadoraRateio.calcular(
                    repository.listarPessoasParaRatear(),
                    repository.listarDespesas()
                )
            }
            _uiState.value = RateioUiState(valores, valores.sumOf { it.valorCentavos })
        }
    }

    fun iniciarNovoRateio() {
        viewModelScope.launch {
            withContext(io) { repository.iniciarNovoRateio() }
            _uiState.value = RateioUiState()
        }
    }
}
