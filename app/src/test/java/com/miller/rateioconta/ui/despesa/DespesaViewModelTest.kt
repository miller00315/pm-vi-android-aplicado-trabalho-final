package com.miller.rateioconta.ui.despesa

import com.miller.rateioconta.R
import com.miller.rateioconta.data.RateioRepositoryEmMemoria
import com.miller.rateioconta.model.Despesa
import com.miller.rateioconta.ui.Mensagem
import com.miller.rateioconta.ui.RegraDispatcherPrincipal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class DespesaViewModelTest {

    @get:Rule
    val principal = RegraDispatcherPrincipal()

    private val repository = RateioRepositoryEmMemoria()
    private var localidade: Locale = Locale.forLanguageTag("pt-BR")
    private val viewModel = DespesaViewModel(repository, principal.dispatcher) { localidade }
    private val estado get() = viewModel.uiState.value

    @Test
    fun estadoInicial_despesaCompartilhadaMarcada() {
        assertTrue(estado.compartilhada)
        assertEquals("", estado.valor)
    }

    @Test
    fun carregar_selecionaPrimeiraPessoaComoPagante() {
        listOf("Ana", "Bia").forEach(repository::cadastrarPessoa)

        viewModel.carregar()

        assertEquals(listOf("Ana", "Bia"), estado.pessoas)
        assertEquals("Ana", estado.quemPaga)
    }

    @Test
    fun carregar_mantemPaganteEscolhidoSeAindaParticipa() {
        listOf("Ana", "Bia").forEach(repository::cadastrarPessoa)
        viewModel.carregar()
        viewModel.selecionarQuemPaga("Bia")

        viewModel.carregar()

        assertEquals("Bia", estado.quemPaga)
    }

    @Test
    fun adicionar_compartilhada_gravaSemPaganteELimpaOValor() {
        viewModel.alterarValor("45,50")

        viewModel.adicionar()

        assertEquals(listOf(Despesa(1, 4550, true, null)), repository.listarDespesas())
        assertEquals("", estado.valor)
        assertEquals(Mensagem(R.string.despesa_sucesso), estado.mensagem)
        assertEquals(4550L, estado.totalCentavos)
    }

    @Test
    fun adicionar_especifica_gravaComOPaganteEscolhido() {
        listOf("Ana", "Bia").forEach(repository::cadastrarPessoa)
        viewModel.carregar()
        viewModel.alterarCompartilhada(false)
        viewModel.selecionarQuemPaga("Bia")
        viewModel.alterarValor("10")

        viewModel.adicionar()

        assertEquals(listOf(Despesa(1, 1000, false, "Bia")), repository.listarDespesas())
    }

    @Test
    fun adicionar_especificaSemPessoas_avisaSemGravar() {
        viewModel.alterarCompartilhada(false)
        viewModel.alterarValor("10")

        viewModel.adicionar()

        assertEquals(Mensagem(R.string.despesa_sem_pessoas, erro = true), estado.mensagem)
        assertTrue(repository.listarDespesas().isEmpty())
    }

    @Test
    fun adicionar_valorInvalidoOuZero_avisaSemGravar() {
        listOf("", "abc", "0", "0,00", "-5").forEach { valor ->
            viewModel.alterarValor(valor)
            viewModel.adicionar()
            assertEquals(valor, Mensagem(R.string.despesa_valor_invalido, erro = true), estado.mensagem)
        }
        assertTrue(repository.listarDespesas().isEmpty())
    }

    @Test
    fun adicionar_maisDeDuasCasas_recusaEmVezDeArredondar() {
        viewModel.alterarValor("10,555")

        viewModel.adicionar()

        assertEquals(Mensagem(R.string.despesa_valor_invalido, erro = true), estado.mensagem)
        assertEquals("10,555", estado.valor)
        assertTrue(repository.listarDespesas().isEmpty())
    }

    @Test
    fun adicionar_usaAPontuacaoDoPaisDoAparelho() {
        localidade = Locale.forLanguageTag("en-US")
        viewModel.alterarValor("1,234.50")

        viewModel.adicionar()

        assertEquals(123450L, repository.listarDespesas().single().valorCentavos)
    }

    @Test
    fun remover_tiraDaListaEDoTotal() {
        val id = repository.adicionarDespesa(1000, compartilhada = true, pessoa = null)
        repository.adicionarDespesa(500, compartilhada = true, pessoa = null)
        viewModel.carregar()

        viewModel.remover(id)

        assertEquals(listOf(500L), estado.despesas.map { it.valorCentavos })
        assertEquals(500L, estado.totalCentavos)
    }

    @Test
    fun alterarCompartilhada_limpaMensagem() {
        viewModel.adicionar()

        viewModel.alterarCompartilhada(false)

        assertEquals(null, estado.mensagem)
        assertEquals(false, estado.compartilhada)
    }
}
