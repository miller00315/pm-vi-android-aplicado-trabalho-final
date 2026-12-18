package com.miller.rateioconta.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Conversão entre centavos e texto na moeda e na pontuação do país do aparelho.
 *
 * Os valores circulam sempre como centavos inteiros ([Long]), de modo que nenhuma conta usa
 * ponto flutuante. Formatar nunca arredonda (as duas casas decimais são exatas) e converter
 * recusa textos com mais de duas casas em vez de arredondá-los.
 */
object Moeda {

    private const val CASAS_DECIMAIS = 2

    /** Moeda usada quando o idioma não indica o país (ex.: só "pt" ou só "en"). */
    private val MOEDA_PADRAO: Currency = Currency.getInstance("BRL")

    private val SIMBOLOS_CONHECIDOS = listOf("R$", "US$", "$", "€")

    fun moeda(local: Locale = Locale.getDefault()): Currency =
        if (local.country.isEmpty()) MOEDA_PADRAO
        else runCatching { Currency.getInstance(local) }.getOrNull() ?: MOEDA_PADRAO

    /** Formata centavos, por exemplo "R$ 1.234,56", "$1,234.56" ou "1.234,56 €". */
    fun formatar(centavos: Long, local: Locale = Locale.getDefault()): String =
        formato(local).format(BigDecimal.valueOf(centavos, CASAS_DECIMAIS))

    fun simbolo(local: Locale = Locale.getDefault()): String =
        formato(local).decimalFormatSymbols.currencySymbol

    fun simboloAntesDoValor(local: Locale = Locale.getDefault()): Boolean {
        val padrao = formato(local).toPattern().substringBefore(';')
        val posicaoSimbolo = padrao.indexOf('¤')
        val posicaoNumero = padrao.indexOfFirst { it == '#' || it == '0' }
        return posicaoSimbolo in 0 until posicaoNumero
    }

    /**
     * Converte o texto digitado em centavos, seguindo a pontuação de [local]. Também aceita o
     * outro separador decimal ("45.50" no Brasil, "45,50" nos EUA), porque há teclados numéricos
     * que só oferecem um deles. Retorna null se o texto não for um valor válido, for negativo ou
     * tiver mais de duas casas decimais.
     */
    fun paraCentavos(texto: String, local: Locale = Locale.getDefault()): Long? {
        var limpo = texto
        (listOf(simbolo(local)) + SIMBOLOS_CONHECIDOS).forEach { limpo = limpo.replace(it, "") }
        limpo = limpo.filterNot { it.isWhitespace() }
        if (limpo.isEmpty() || !limpo.all { it.isDigit() || it == ',' || it == '.' }) return null

        val normalizado = normalizarSeparadores(limpo, DecimalFormatSymbols.getInstance(local).groupingSeparator)
            ?: return null
        if (!Regex("""^\d+(\.\d{1,2})?$""").matches(normalizado)) return null

        return try {
            BigDecimal(normalizado)
                .setScale(CASAS_DECIMAIS, RoundingMode.UNNECESSARY)
                .movePointRight(CASAS_DECIMAIS)
                .longValueExact()
        } catch (_: ArithmeticException) {
            null
        }
    }

    /** Deixa o texto só com dígitos e, se houver, um ponto como separador decimal. */
    private fun normalizarSeparadores(texto: String, agrupamentoLocal: Char): String? {
        val ultimaVirgula = texto.lastIndexOf(',')
        val ultimoPonto = texto.lastIndexOf('.')
        return when {
            ultimaVirgula < 0 && ultimoPonto < 0 -> texto
            ultimaVirgula >= 0 && ultimoPonto >= 0 -> {
                val decimal = if (ultimaVirgula > ultimoPonto) ',' else '.'
                val agrupamento = if (decimal == ',') '.' else ','
                val inteiro = texto.substringBeforeLast(decimal)
                val fracao = texto.substringAfterLast(decimal)
                if (!agrupamentoValido(inteiro, agrupamento)) null
                else inteiro.replace(agrupamento.toString(), "") + "." + fracao
            }
            else -> {
                val separador = if (ultimaVirgula >= 0) ',' else '.'
                when {
                    // "1.234" no Brasil ou "1,234" nos EUA: separador de milhar do próprio país.
                    separador == agrupamentoLocal && agrupamentoValido(texto, separador) ->
                        texto.replace(separador.toString(), "")
                    texto.count { it == separador } == 1 -> texto.replace(separador, '.')
                    else -> null
                }
            }
        }
    }

    /** "1234" e "1.234.567" são partes inteiras válidas; "12.34" e "1.2.3" não são. */
    private fun agrupamentoValido(inteiro: String, separador: Char): Boolean =
        Regex("""^\d{1,3}(${Regex.escape(separador.toString())}\d{3})*$""").matches(inteiro) ||
            Regex("""^\d+$""").matches(inteiro)

    private fun formato(local: Locale): DecimalFormat =
        (NumberFormat.getCurrencyInstance(local) as DecimalFormat).apply {
            currency = moeda(local)
            minimumFractionDigits = CASAS_DECIMAIS
            maximumFractionDigits = CASAS_DECIMAIS
            roundingMode = RoundingMode.UNNECESSARY
        }
}
