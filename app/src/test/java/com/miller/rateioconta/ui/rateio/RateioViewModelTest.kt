package com.miller.rateioconta.ui.rateio

import com.miller.rateioconta.data.RateioRepositoryEmMemoria
import com.miller.rateioconta.model.ValorPorPessoa
import com.miller.rateioconta.ui.RegraDispatcherPrincipal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RateioViewModelTest {

    @get:Rule
    val principal = RegraDispatcherPrincipal()

    private val repository = RateioRepositoryEmMemoria()
    private val viewModel = RateioViewModel(repository, principal.dispatcher)
    private val estado get() = viewModel.uiState.value

    @Test
    fun carregar_calculaOExemploDoEnunciado() {
        listOf("Maria da Silva", "José Pereira", "Pedro Lima").forEach(repository::cadastrarPessoa)
        repository.adicionarDespesa(4500, compartilhada = true, pessoa = null)
        repository.adicionarDespesa(1500, compartilhada = true, pessoa = null)
        repository.adicionarDespesa(1000, compartilhada = false, pessoa = "José Pereira")

        viewModel.carregar()

        assertEquals(
            listOf(
                ValorPorPessoa("Maria da Silva", 2000),
                ValorPorPessoa("José Pereira", 3000),
                ValorPorPessoa("Pedro Lima", 2000)
            ),
            estado.valores
        )
        assertEquals(7000L, estado.totalCentavos)
    }

    @Test
    fun carregar_divisaoNaoExata_totalIgualAoLancado() {
        listOf("A", "B", "C").forEach(repository::cadastrarPessoa)
        repository.adicionarDespesa(10000, compartilhada = true, pessoa = null)

        viewModel.carregar()

        assertEquals(listOf(3334L, 3333L, 3333L), estado.valores.map { it.valorCentavos })
        assertEquals(10000L, estado.totalCentavos)
    }

    @Test
    fun iniciarNovoRateio_limpaTelaERepositorio() {
        repository.cadastrarPessoa("Ana")
        repository.adicionarDespesa(1000, compartilhada = true, pessoa = null)
        viewModel.carregar()

        viewModel.iniciarNovoRateio()

        assertTrue(estado.valores.isEmpty())
        assertEquals(0L, estado.totalCentavos)
        assertTrue(repository.listarDespesas().isEmpty())
        assertEquals(listOf("Ana"), repository.sugerirNomes("A"))
    }
}
