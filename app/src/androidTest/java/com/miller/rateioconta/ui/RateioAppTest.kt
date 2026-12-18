package com.miller.rateioconta.ui

import android.content.Context
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.miller.rateioconta.R
import com.miller.rateioconta.data.RateioDatabaseHelper
import com.miller.rateioconta.data.RateioRepository
import com.miller.rateioconta.data.RateioRepositorySQLite
import com.miller.rateioconta.domain.Moeda
import com.miller.rateioconta.ui.theme.RateioContaTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class RateioAppTest {

    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var helper: RateioDatabaseHelper
    private lateinit var repository: RateioRepository

    @Before
    fun setUp() {
        helper = RateioDatabaseHelper(context, nome = null)
        repository = RateioRepositorySQLite(helper)
        compose.setContent { RateioContaTheme { RateioApp(repository) } }
    }

    @After
    fun tearDown() {
        helper.close()
    }

    @Test
    fun menuPrincipal_exibeAsTresOpcoes() {
        compose.onNodeWithText(texto(R.string.menu_cadastro)).assertExists()
        compose.onNodeWithText(texto(R.string.menu_despesas)).assertExists()
        compose.onNodeWithText(texto(R.string.menu_rateio)).assertExists()
    }

    @Test
    fun fluxoCompleto_exemploDoEnunciado() {
        abrir(TestTags.MENU_CADASTRO)
        listOf("Maria da Silva", "José Pereira", "Pedro Lima").forEach(::cadastrar)
        voltar()

        abrir(TestTags.MENU_DESPESAS)
        adicionarDespesa("45,00")
        adicionarDespesa("15")
        adicionarDespesa("10", pagante = "José Pereira")
        esperarItem(reais(1000), texto(R.string.despesa_item_especifica, "José Pereira"))
        voltar()

        abrir(TestTags.MENU_RATEIO)
        esperarItem("Maria da Silva", reais(2000))
        esperarItem("José Pereira", reais(3000))
        esperarItem("Pedro Lima", reais(2000))
        compose.onNodeWithTag(TestTags.TOTAL_RATEIO).assertTextContains(reais(7000), substring = true)

        assertEquals(3, repository.listarDespesas().size)
    }

    @Test
    fun cadastro_sugereNomesDeTodasAsPessoas() {
        repository.cadastrarPessoa("Mariana Souza")
        repository.iniciarNovoRateio()
        abrir(TestTags.MENU_CADASTRO)

        compose.onNodeWithTag(TestTags.CAMPO_NOME).performTextInput("Mar")
        compose.waitUntilAtLeastOneExists(hasTestTag(TestTags.SUGESTAO + "Mariana Souza"), TIMEOUT)
        compose.onNodeWithTag(TestTags.SUGESTAO + "Mariana Souza").performClick()
        compose.onNodeWithTag(TestTags.CAMPO_NOME).assertTextContains("Mariana Souza")
        compose.onNodeWithTag(TestTags.BOTAO_CADASTRAR).performClick()

        esperarTexto(texto(R.string.cadastro_sucesso, "Mariana Souza"))
        compose.waitUntil(TIMEOUT) { repository.listarPessoasParaRatear() == listOf("Mariana Souza") }
    }

    @Test
    fun cadastro_avisaNomeDuplicadoEVazio() {
        abrir(TestTags.MENU_CADASTRO)
        compose.onNodeWithTag(TestTags.BOTAO_CADASTRAR).performClick()
        esperarTexto(texto(R.string.cadastro_nome_vazio))

        cadastrar("Pedro Lima")
        compose.onNodeWithTag(TestTags.CAMPO_NOME).performTextInput("Pedro Lima")
        compose.onNodeWithTag(TestTags.BOTAO_CADASTRAR).performClick()
        esperarTexto(texto(R.string.cadastro_duplicado, "Pedro Lima"))
    }

    @Test
    fun despesa_compartilhadaDesabilitaQuemPaga() {
        repository.cadastrarPessoa("Maria da Silva")
        abrir(TestTags.MENU_DESPESAS)

        compose.onNodeWithTag(TestTags.CHECK_COMPARTILHADA).assertIsOn()
        compose.onNodeWithTag(TestTags.CAMPO_QUEM_PAGA).assertIsNotEnabled()

        compose.onNodeWithTag(TestTags.CHECK_COMPARTILHADA).performClick()
        compose.onNodeWithTag(TestTags.CHECK_COMPARTILHADA).assertIsOff()
        compose.onNodeWithTag(TestTags.CAMPO_QUEM_PAGA).assertIsEnabled()
        compose.waitUntil(TIMEOUT) { existeTexto("Maria da Silva") }
    }

    @Test
    fun despesa_validaValor() {
        abrir(TestTags.MENU_DESPESAS)
        compose.onNodeWithTag(TestTags.CAMPO_VALOR).performTextInput("abc")
        compose.onNodeWithTag(TestTags.BOTAO_ADICIONAR).performClick()

        esperarTexto(texto(R.string.despesa_valor_invalido))
        assertEquals(0, repository.listarDespesas().size)
    }

    @Test
    fun despesa_especificaSemPessoasCadastradas() {
        abrir(TestTags.MENU_DESPESAS)
        compose.onNodeWithTag(TestTags.CAMPO_VALOR).performTextInput("10")
        compose.onNodeWithTag(TestTags.CHECK_COMPARTILHADA).performClick()
        compose.onNodeWithTag(TestTags.BOTAO_ADICIONAR).performClick()

        esperarTexto(texto(R.string.despesa_sem_pessoas))
        assertEquals(0, repository.listarDespesas().size)
    }

    @Test
    fun despesa_removerDaLista() {
        repository.adicionarDespesa(4500, compartilhada = true, pessoa = null)
        abrir(TestTags.MENU_DESPESAS)
        esperarItem(reais(4500), texto(R.string.despesa_item_compartilhada))

        compose.onNodeWithContentDescription(texto(R.string.despesa_remover)).performClick()

        esperarTexto(texto(R.string.despesa_lista_vazia))
        assertEquals(0, repository.listarDespesas().size)
    }

    @Test
    fun rateio_novoRateioLimpaAContaAposConfirmar() {
        repository.cadastrarPessoa("Maria da Silva")
        repository.adicionarDespesa(3000, compartilhada = true, pessoa = null)
        abrir(TestTags.MENU_RATEIO)
        esperarItem("Maria da Silva", reais(3000))

        compose.onNodeWithTag(TestTags.BOTAO_NOVO_RATEIO).performClick()
        compose.onNodeWithText(texto(R.string.cancelar)).performClick()
        compose.onNode(item("Maria da Silva", reais(3000))).assertExists()

        compose.onNodeWithTag(TestTags.BOTAO_NOVO_RATEIO).performClick()
        compose.onNodeWithText(texto(R.string.confirmar)).performClick()

        esperarTexto(texto(R.string.rateio_vazio))
        assertEquals(0, repository.listarDespesas().size)
        assertEquals(listOf("Maria da Silva"), repository.sugerirNomes("Ma"))
    }

    @Test
    fun telaRecarregaDadosAoVoltar() {
        abrir(TestTags.MENU_RATEIO)
        esperarTexto(texto(R.string.rateio_vazio))
        voltar()

        repository.cadastrarPessoa("Pedro Lima")
        abrir(TestTags.MENU_RATEIO)

        esperarItem("Pedro Lima", reais(0))
    }

    private fun abrir(tagMenu: String) {
        compose.onNodeWithTag(tagMenu).performClick()
        compose.waitForIdle()
    }

    private fun voltar() {
        compose.onNodeWithContentDescription(texto(R.string.voltar)).performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag(TestTags.MENU_CADASTRO), TIMEOUT)
    }

    private fun cadastrar(nome: String) {
        compose.onNodeWithTag(TestTags.CAMPO_NOME).performTextReplacement(nome)
        compose.onNodeWithTag(TestTags.BOTAO_CADASTRAR).performClick()
        esperarTexto(texto(R.string.cadastro_sucesso, nome))
    }

    private fun adicionarDespesa(valor: String, pagante: String? = null) {
        val compartilhadaMarcada = runCatching {
            compose.onNodeWithTag(TestTags.CHECK_COMPARTILHADA).assertIsOn()
        }.isSuccess
        if (compartilhadaMarcada == (pagante != null)) {
            compose.onNodeWithTag(TestTags.CHECK_COMPARTILHADA).performClick()
        }
        if (pagante != null) {
            compose.onNodeWithTag(TestTags.CAMPO_QUEM_PAGA).performClick()
            compose.waitUntilAtLeastOneExists(hasTestTag(TestTags.OPCAO_QUEM_PAGA + pagante), TIMEOUT)
            compose.onNodeWithTag(TestTags.OPCAO_QUEM_PAGA + pagante).performClick()
        }
        val quantidadeAntes = repository.listarDespesas().size
        compose.onNodeWithTag(TestTags.CAMPO_VALOR).performTextReplacement(valor)
        compose.onNodeWithTag(TestTags.BOTAO_ADICIONAR).performClick()
        compose.waitUntil(TIMEOUT) { repository.listarDespesas().size == quantidadeAntes + 1 }
        esperarTexto(texto(R.string.despesa_sucesso))
    }

    private fun esperarTexto(texto: String) {
        compose.waitUntil(TIMEOUT) { existeTexto(texto) }
        rolarAte(hasText(texto))
    }

    /** Espera uma linha de lista que reúna todos os textos (ex.: nome e valor). */
    private fun esperarItem(vararg partes: String) {
        val matcher = item(*partes)
        compose.waitUntil(TIMEOUT) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        rolarAte(matcher)
    }

    private fun item(vararg partes: String): SemanticsMatcher =
        partes.map { hasText(it) }.reduce { acumulado, proximo -> acumulado and proximo }

    private fun rolarAte(matcher: SemanticsMatcher) {
        listOf(TestTags.LISTA_PESSOAS, TestTags.LISTA_DESPESAS, TestTags.LISTA_RATEIO).forEach { tag ->
            runCatching { compose.onNodeWithTag(tag).performScrollToNode(matcher) }
        }
    }

    private fun existeTexto(texto: String): Boolean =
        compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()

    private fun texto(id: Int, vararg args: Any): String = context.getString(id, *args)

    /** Valor formatado como a tela mostra, no idioma e país em uso no aparelho. */
    private fun reais(centavos: Long): String =
        Moeda.formatar(centavos, context.resources.configuration.locales[0])

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
