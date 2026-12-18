package com.miller.rateioconta

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.miller.rateioconta.data.RateioRepository
import com.miller.rateioconta.ui.TestTags
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Abre o app real em cada idioma suportado, usando o idioma por aplicativo do Android 13+
 * (o mesmo de Configurações › Apps › Idioma), e confere textos traduzidos, moeda do país,
 * digitação no formato local e o arredondamento dos centavos no rateio.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class InternacionalizacaoTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val repository: RateioRepository = (context as RateioApplication).repository
    private var scenario: ActivityScenario<MainActivity>? = null

    /** Textos e valores esperados, escritos à mão para provar que a tradução foi aplicada. */
    private data class Idioma(
        val tag: String,
        val titulo: String,
        val menu: List<String>,
        val rotuloValor: String,
        val simbolo: String,
        val milDigitado: String,
        val pessoasNaMesa: String,
        val partes: List<String>
    )

    @Before
    fun preparar() {
        assumeTrue("Idioma por aplicativo exige Android 13+", Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        repository.iniciarNovoRateio()
    }

    @After
    fun restaurar() {
        scenario?.close()
        repository.iniciarNovoRateio()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.getEmptyLocaleList()
        }
    }

    @Test
    fun portugues_brasil() = validar(
        Idioma(
            tag = "pt-BR",
            titulo = "Rateio da Conta",
            menu = listOf("Cadastro de Pessoas", "Lançar Despesas", "Ratear Conta"),
            rotuloValor = "Valor",
            simbolo = "R$",
            milDigitado = "1.000,00",
            pessoasNaMesa = "3 pessoas na mesa",
            partes = listOf("R$ 333,34", "R$ 333,33", "R$ 333,33")
        )
    )

    @Test
    fun ingles_eua() = validar(
        Idioma(
            tag = "en-US",
            titulo = "Split the Tab",
            menu = listOf("Add People", "Add Expenses", "Split the Bill"),
            rotuloValor = "Amount",
            simbolo = "$",
            milDigitado = "1,000.00",
            pessoasNaMesa = "3 people at the table",
            partes = listOf("$333.34", "$333.33", "$333.33")
        )
    )

    @Test
    fun espanhol_espanha() = validar(
        Idioma(
            tag = "es-ES",
            titulo = "Cuenta Compartida",
            menu = listOf("Registrar Personas", "Agregar Gastos", "Dividir la Cuenta"),
            rotuloValor = "Importe",
            simbolo = "€",
            milDigitado = "1.000,00",
            pessoasNaMesa = "3 personas en la mesa",
            partes = listOf("333,34 €", "333,33 €", "333,33 €")
        )
    )

    private fun validar(idioma: Idioma) {
        context.getSystemService(LocaleManager::class.java).applicationLocales =
            LocaleList.forLanguageTags(idioma.tag)
        val pessoas = listOf("Ana", "Bruno", "Carla")
        pessoas.forEach(repository::cadastrarPessoa)

        val cenario = ActivityScenario.launch(MainActivity::class.java).also { scenario = it }
        cenario.onActivity {
            assertEquals(idioma.tag, it.resources.configuration.locales[0].toLanguageTag())
        }

        // Menu traduzido
        esperar(texto(idioma.titulo))
        idioma.menu.forEach { esperar(texto(it)) }

        // Despesas: rótulo traduzido, valor digitado no formato do país e exibido na moeda local
        compose.onNodeWithTag(TestTags.MENU_DESPESAS).performClick()
        esperar(texto(idioma.rotuloValor))
        compose.onNodeWithTag(TestTags.CAMPO_VALOR).performTextReplacement(idioma.milDigitado)
        compose.onNodeWithTag(TestTags.BOTAO_ADICIONAR).performClick()
        compose.waitUntil(TIMEOUT) { repository.listarDespesas().map { it.valorCentavos } == listOf(100000L) }
        esperar(hasTestTag(TestTags.ITEM_DESPESA) and texto(idioma.simbolo, contem = true))
        Espresso.closeSoftKeyboard()
        Espresso.pressBack()
        esperar(hasTestTag(TestTags.MENU_RATEIO))

        // Rateio: plural traduzido e centavos distribuídos sem perda (333,34 + 333,33 + 333,33)
        compose.onNodeWithTag(TestTags.MENU_RATEIO).performClick()
        esperar(texto(idioma.pessoasNaMesa))
        pessoas.zip(idioma.partes).forEach { (pessoa, valor) -> esperar(texto(pessoa) and texto(valor)) }
    }

    private fun esperar(matcher: SemanticsMatcher) = compose.waitUntilAtLeastOneExists(matcher, TIMEOUT)

    /** Compara o texto da tela trocando os espaços inseparáveis que a formatação de moeda usa. */
    private fun texto(esperado: String, contem: Boolean = false) = SemanticsMatcher("texto \"$esperado\"") { no ->
        val textos = no.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
            listOfNotNull(no.config.getOrNull(SemanticsProperties.EditableText)?.text)
        textos.map { it.replace('\u00A0', ' ').replace('\u202F', ' ') }
            .any { if (contem) it.contains(esperado) else it == esperado }
    }

    private companion object {
        const val TIMEOUT = 8_000L
    }
}
