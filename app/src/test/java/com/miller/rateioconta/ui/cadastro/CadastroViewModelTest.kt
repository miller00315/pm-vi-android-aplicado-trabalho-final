package com.miller.rateioconta.ui.cadastro

import com.miller.rateioconta.R
import com.miller.rateioconta.data.RateioRepositoryEmMemoria
import com.miller.rateioconta.ui.Mensagem
import com.miller.rateioconta.ui.RegraDispatcherPrincipal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CadastroViewModelTest {

    @get:Rule
    val principal = RegraDispatcherPrincipal()

    private val repository = RateioRepositoryEmMemoria()
    private val viewModel = CadastroViewModel(repository, principal.dispatcher)
    private val estado get() = viewModel.uiState.value

    @Test
    fun carregar_trazParticipantesDoRepositorio() {
        repository.cadastrarPessoa("Ana")

        viewModel.carregar()

        assertEquals(listOf("Ana"), estado.pessoas)
    }

    @Test
    fun cadastrar_nomeNovo_gravaLimpaOCampoEAvisaSucesso() {
        viewModel.alterarNome("Maria da Silva")

        viewModel.cadastrar()

        assertEquals(listOf("Maria da Silva"), repository.listarPessoasParaRatear())
        assertEquals("", estado.nome)
        assertEquals(listOf("Maria da Silva"), estado.pessoas)
        assertEquals(Mensagem(R.string.cadastro_sucesso, listOf("Maria da Silva")), estado.mensagem)
    }

    @Test
    fun cadastrar_participanteRepetido_mantemONomeEAvisaErro() {
        repository.cadastrarPessoa("Pedro Lima")
        viewModel.alterarNome("pedro lima")

        viewModel.cadastrar()

        assertEquals("pedro lima", estado.nome)
        assertEquals(Mensagem(R.string.cadastro_duplicado, listOf("pedro lima"), erro = true), estado.mensagem)
        assertEquals(listOf("Pedro Lima"), repository.listarPessoasParaRatear())
    }

    @Test
    fun cadastrar_nomeEmBranco_avisaErroSemGravar() {
        viewModel.alterarNome("   ")

        viewModel.cadastrar()

        assertEquals(Mensagem(R.string.cadastro_nome_vazio, erro = true), estado.mensagem)
        assertTrue(repository.listarPessoasParaRatear().isEmpty())
    }

    @Test
    fun alterarNome_sugereNomesDoHistoricoSemRepetirODigitado() {
        listOf("Mariana", "Marina", "Pedro").forEach(repository::cadastrarPessoa)
        repository.iniciarNovoRateio()

        viewModel.alterarNome("Mar")
        assertEquals(listOf("Mariana", "Marina"), estado.sugestoes)

        viewModel.alterarNome("marina")
        assertEquals(emptyList<String>(), estado.sugestoes)
    }

    @Test
    fun alterarNome_limpaMensagemAnterior() {
        viewModel.cadastrar()

        viewModel.alterarNome("A")

        assertEquals(null, estado.mensagem)
    }

    @Test
    fun selecionarSugestao_preencheONomeEFechaAsSugestoes() {
        repository.cadastrarPessoa("Mariana")
        viewModel.alterarNome("Ma")

        viewModel.selecionarSugestao("Mariana")

        assertEquals("Mariana", estado.nome)
        assertTrue(estado.sugestoes.isEmpty())
    }
}
