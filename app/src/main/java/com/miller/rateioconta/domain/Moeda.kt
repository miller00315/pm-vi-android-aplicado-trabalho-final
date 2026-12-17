package com.miller.rateioconta.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Moeda {

    private val simbolos = DecimalFormatSymbols(Locale.forLanguageTag("pt-BR"))

    /** Formata centavos como "R$ 1.234,56". */
    fun formatar(centavos: Long): String {
        val formato = DecimalFormat("#,##0.00", simbolos)
        return "R$ " + formato.format(BigDecimal.valueOf(centavos, 2))
    }

    /**
     * Converte o texto digitado em centavos. Aceita vírgula ou ponto como separador decimal
     * ("45", "45,5", "45.50", "1.234,56"). Retorna null se o texto não for um valor válido
     * ou tiver mais de duas casas decimais.
     */
    fun paraCentavos(texto: String): Long? {
        var limpo = texto.trim().removePrefix("R$").trim().replace(" ", "")
        if (limpo.isEmpty()) return null

        val ultimaVirgula = limpo.lastIndexOf(',')
        val ultimoPonto = limpo.lastIndexOf('.')
        limpo = when {
            ultimaVirgula >= 0 && ultimoPonto >= 0 ->
                if (ultimaVirgula > ultimoPonto) limpo.replace(".", "").replace(',', '.')
                else limpo.replace(",", "")
            ultimaVirgula >= 0 -> limpo.replace(',', '.')
            else -> limpo
        }

        if (!Regex("""^\d+(\.\d{1,2})?$""").matches(limpo)) return null
        return try {
            BigDecimal(limpo).setScale(2, RoundingMode.UNNECESSARY).movePointRight(2).longValueExact()
        } catch (_: ArithmeticException) {
            null
        }
    }
}
