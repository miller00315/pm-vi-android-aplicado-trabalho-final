package com.miller.rateioconta

import android.app.Activity
import android.content.Context
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.runner.lifecycle.ActivityLifecycleCallback
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.miller.rateioconta.data.RateioRepository
import com.miller.rateioconta.domain.Moeda
import com.miller.rateioconta.ui.TestTags
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Testes de ciclo de vida com a [MainActivity] real, o banco SQLite do aplicativo e a navegação
 * completa. Cada teste controla a Activity com [ActivityScenario]: recriação (como na rotação da
 * tela), ida para segundo plano, retorno e destruição.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class MainActivityCicloDeVidaTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val repository: RateioRepository = (context as RateioApplication).repository
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun limparRateio() {
        repository.iniciarNovoRateio()
    }

    @After
    fun encerrar() {
        scenario?.close()
        repository.iniciarNovoRateio()
    }

    @Test
    fun cicloDeVida_percorreTodasAsEtapasDaActivity() {
        val etapas = CopyOnWriteArrayList<Stage>()
        val monitor = ActivityLifecycleCallback { activity: Activity, etapa: Stage ->
            if (activity is MainActivity) etapas += etapa
        }
        ActivityLifecycleMonitorRegistry.getInstance().addLifecycleCallback(monitor)
        try {
            val cenario = abrirApp()
            cenario.moveToState(Lifecycle.State.CREATED) // segundo plano: onPause, onStop
            cenario.moveToState(Lifecycle.State.RESUMED) // retorno: onRestart, onStart, onResume
            cenario.close() // onPause, onStop, onDestroy
            scenario = null
        } finally {
            ActivityLifecycleMonitorRegistry.getInstance().removeLifecycleCallback(monitor)
        }

        assertEquals(
            listOf(
                Stage.PRE_ON_CREATE, Stage.CREATED, Stage.STARTED, Stage.RESUMED,
                Stage.PAUSED, Stage.STOPPED,
                Stage.RESTARTED, Stage.STARTED, Stage.RESUMED,
                Stage.PAUSED, Stage.STOPPED, Stage.DESTROYED
            ),
            etapas.toList()
        )
    }

    @Test
    fun recriacao_mantemTelaETextoDigitadoNoCadastro() {
        val cenario = abrirApp()
        val antes = instancia(cenario)
        abrir(TestTags.MENU_CADASTRO)
        compose.onNodeWithTag(TestTags.CAMPO_NOME).performTextInput("Ana Clara")

        cenario.recreate()

        assertNotSame(antes, instancia(cenario))
        compose.onNodeWithTag(TestTags.CAMPO_NOME).assertTextContains("Ana Clara")
        compose.onNodeWithTag(TestTags.BOTAO_CADASTRAR).performClick()
        esperar(hasText(texto(R.string.cadastro_sucesso, "Ana Clara")))
        compose.waitUntil(TIMEOUT) { repository.listarPessoasParaRatear() == listOf("Ana Clara") }
    }

    @Test
    fun recriacao_mantemDespesaEmEdicao() {
        repository.cadastrarPessoa("Carlos Souza")
        val cenario = abrirApp()
        abrir(TestTags.MENU_DESPESAS)
        compose.onNodeWithTag(TestTags.CAMPO_VALOR).performTextReplacement("12,50")
        compose.onNodeWithTag(TestTags.CHECK_COMPARTILHADA).performClick()

        cenario.recreate()

        compose.onNodeWithTag(TestTags.CAMPO_VALOR).assertTextContains("12,50")
        compose.onNodeWithTag(TestTags.CHECK_COMPARTILHADA).assertIsOff()
        compose.onNodeWithTag(TestTags.CAMPO_QUEM_PAGA).assertIsEnabled()
        compose.onNodeWithTag(TestTags.CAMPO_QUEM_PAGA).assertTextContains("Carlos Souza")
    }

    @Test
    fun retornoDoSegundoPlano_recarregaDadosDoBanco() {
        repository.cadastrarPessoa("Diana Rocha")
        val cenario = abrirApp()
        abrir(TestTags.MENU_RATEIO)
        esperar(item("Diana Rocha", reais(0)))

        cenario.moveToState(Lifecycle.State.CREATED)
        repository.adicionarDespesa(3000, compartilhada = true, pessoa = null)
        repository.cadastrarPessoa("Eduardo Melo")
        cenario.moveToState(Lifecycle.State.RESUMED)

        esperar(item("Diana Rocha", reais(1500)))
        esperar(item("Eduardo Melo", reais(1500)))
        compose.onNodeWithTag(TestTags.TOTAL_RATEIO).assertTextContains(reais(3000))
    }

    @Test
    fun destruirEReabrirActivity_preservaDadosNoSQLite() {
        val primeiro = abrirApp()
        abrir(TestTags.MENU_CADASTRO)
        compose.onNodeWithTag(TestTags.CAMPO_NOME).performTextInput("Fernanda Alves")
        compose.onNodeWithTag(TestTags.BOTAO_CADASTRAR).performClick()
        esperar(hasText(texto(R.string.cadastro_sucesso, "Fernanda Alves")))
        voltarAoMenu()
        abrir(TestTags.MENU_DESPESAS)
        compose.onNodeWithTag(TestTags.CAMPO_VALOR).performTextReplacement("25")
        compose.onNodeWithTag(TestTags.BOTAO_ADICIONAR).performClick()
        compose.waitUntil(TIMEOUT) { repository.listarDespesas().size == 1 }

        primeiro.close()
        assertEquals(Lifecycle.State.DESTROYED, primeiro.state)
        scenario = null

        abrirApp()
        abrir(TestTags.MENU_RATEIO)
        esperar(item("Fernanda Alves", reais(2500)))
    }

    @Test
    fun botaoVoltar_retornaAoMenuEEncerraNoMenu() {
        val cenario = abrirApp()
        abrir(TestTags.MENU_RATEIO)

        voltarAoMenu()
        compose.onNodeWithText(texto(R.string.menu_subtitulo)).assertExists()

        Espresso.pressBackUnconditionally()
        compose.waitUntil(TIMEOUT) { cenario.state == Lifecycle.State.DESTROYED }
        scenario = null
    }

    private fun abrirApp(): ActivityScenario<MainActivity> {
        val novo = ActivityScenario.launch(MainActivity::class.java)
        scenario = novo
        compose.waitUntilAtLeastOneExists(hasTestTag(TestTags.MENU_CADASTRO), TIMEOUT)
        assertEquals(Lifecycle.State.RESUMED, novo.state)
        return novo
    }

    private fun abrir(tagMenu: String) {
        compose.onNodeWithTag(tagMenu).performClick()
        compose.waitForIdle()
    }

    private fun voltarAoMenu() {
        Espresso.closeSoftKeyboard()
        Espresso.pressBack()
        compose.waitUntilAtLeastOneExists(hasTestTag(TestTags.MENU_CADASTRO), TIMEOUT)
    }

    private fun instancia(cenario: ActivityScenario<MainActivity>): MainActivity {
        var atual: MainActivity? = null
        cenario.onActivity { atual = it }
        return checkNotNull(atual)
    }

    private fun esperar(matcher: SemanticsMatcher) =
        compose.waitUntilAtLeastOneExists(matcher, TIMEOUT)

    /** Linha de lista que reúne todos os textos (ex.: nome e valor). */
    private fun item(vararg partes: String): SemanticsMatcher =
        partes.map { hasText(it) }.reduce { acumulado, proximo -> acumulado and proximo }

    private fun texto(id: Int, vararg args: Any): String = context.getString(id, *args)

    /** Valor formatado como a tela mostra, no idioma e país em uso no aparelho. */
    private fun reais(centavos: Long): String =
        Moeda.formatar(centavos, context.resources.configuration.locales[0])

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
