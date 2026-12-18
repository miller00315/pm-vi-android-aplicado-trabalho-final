package com.miller.rateioconta.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Confere os arquivos de tradução direto nos recursos: as mesmas chaves em todos os idiomas, os
 * mesmos marcadores de formatação (%1$s, %d), as formas de plural exigidas e nenhum texto de
 * interface escrito diretamente no código.
 */
class TraducoesTest {

    private val res = File("src/main/res")
    private val padrao = "values"
    private val traducoes = listOf("values-en", "values-es")

    /** Formas de plural exigidas por idioma (regras CLDR usadas pelo Android). */
    private val pluraisExigidos = mapOf(
        "values" to setOf("one", "many", "other"),
        "values-en" to setOf("one", "other"),
        "values-es" to setOf("one", "many", "other")
    )

    private data class Recurso(val textos: Map<String, String>, val plurais: Map<String, Map<String, String>>)

    private fun ler(pasta: String): Recurso {
        val arquivo = File(res, "$pasta/strings.xml")
        assertTrue("Arquivo de tradução ausente: $arquivo", arquivo.exists())
        val raiz = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(arquivo).documentElement

        val textos = elementos(raiz, "string").associate { it.getAttribute("name") to it.textContent }
        val plurais = elementos(raiz, "plurals").associate { plural ->
            plural.getAttribute("name") to
                elementos(plural, "item").associate { it.getAttribute("quantity") to it.textContent }
        }
        return Recurso(textos, plurais)
    }

    private fun elementos(pai: Element, tag: String): List<Element> {
        val nos = pai.getElementsByTagName(tag)
        return (0 until nos.length).map { nos.item(it) as Element }
    }

    private fun marcadores(texto: String): List<String> =
        Regex("""%(\d+\$)?[sd]""").findAll(texto).map { it.value }.sorted().toList()

    @Test
    fun todasAsTraducoesTemAsMesmasChavesDoPadrao() {
        val base = ler(padrao)
        traducoes.forEach { pasta ->
            val traducao = ler(pasta)
            assertEquals("Textos em $pasta", base.textos.keys, traducao.textos.keys)
            assertEquals("Plurais em $pasta", base.plurais.keys, traducao.plurais.keys)
        }
    }

    @Test
    fun nenhumTextoFicaVazio() {
        (listOf(padrao) + traducoes).forEach { pasta ->
            val recurso = ler(pasta)
            recurso.textos.forEach { (chave, texto) -> assertTrue("$pasta/$chave vazio", texto.isNotBlank()) }
            recurso.plurais.forEach { (chave, itens) ->
                itens.forEach { (quantidade, texto) ->
                    assertTrue("$pasta/$chave[$quantidade] vazio", texto.isNotBlank())
                }
            }
        }
    }

    @Test
    fun marcadoresDeFormatacaoSaoOsMesmosEmTodosOsIdiomas() {
        val base = ler(padrao)
        traducoes.forEach { pasta ->
            val traducao = ler(pasta)
            base.textos.forEach { (chave, texto) ->
                assertEquals("$pasta/$chave", marcadores(texto), marcadores(traducao.textos.getValue(chave)))
            }
            base.plurais.forEach { (chave, itens) ->
                val esperado = marcadores(itens.getValue("other"))
                traducao.plurais.getValue(chave).forEach { (quantidade, texto) ->
                    assertEquals("$pasta/$chave[$quantidade]", esperado, marcadores(texto))
                }
            }
        }
    }

    @Test
    fun pluraisTemTodasAsFormasDoIdioma() {
        (listOf(padrao) + traducoes).forEach { pasta ->
            ler(pasta).plurais.forEach { (chave, itens) ->
                assertTrue(
                    "$pasta/$chave precisa de ${pluraisExigidos.getValue(pasta)}, tem ${itens.keys}",
                    itens.keys.containsAll(pluraisExigidos.getValue(pasta))
                )
            }
        }
    }

    @Test
    fun textosTraduzidosRealmenteMudamDeIdioma() {
        val base = ler(padrao)
        traducoes.forEach { pasta ->
            val traducao = ler(pasta)
            listOf("menu_cadastro", "menu_despesas", "menu_rateio", "despesa_compartilhada", "despesa_quem_paga")
                .forEach { chave ->
                    assertTrue("$pasta/$chave igual ao português", base.textos[chave] != traducao.textos[chave])
                }
        }
    }

    @Test
    fun configuracaoDeIdiomasListaTodasAsTraducoes() {
        val config = File(res, "xml/locales_config.xml").readText()
        val declarados = Regex("""android:name="([^"]+)"""").findAll(config).map { it.groupValues[1] }.toSet()

        assertEquals(setOf("pt-BR", "en", "es"), declarados)
        traducoes.forEach { pasta -> assertTrue(pasta, pasta.removePrefix("values-") in declarados) }
        assertTrue(File("src/main/AndroidManifest.xml").readText().contains("@xml/locales_config"))
    }

    @Test
    fun telasNaoTemTextoFixoNoCodigo() {
        val literalDeTela = Regex("""(?:Text\(|text\s*=\s*|contentDescription\s*=\s*|label\s*=\s*)"([^"]*)"""")
        val variavel = Regex("""\$\{[^}]*}|\$\w+""")
        fun temPalavra(literal: String) = variavel.replace(literal, "").any { it.isLetter() }

        val violacoes = File("src/main/java").walkTopDown()
            .filter { it.extension == "kt" && "/ui/" in it.invariantSeparatorsPath }
            .flatMap { arquivo ->
                arquivo.readLines().mapIndexedNotNull { indice, linha ->
                    val fixo = literalDeTela.findAll(linha).any { temPalavra(it.groupValues[1]) }
                    if (fixo) "${arquivo.name}:${indice + 1}: ${linha.trim()}" else null
                }
            }
            .toList()

        assertEquals("Textos que deveriam estar em strings.xml", emptyList<String>(), violacoes)
    }
}
