package com.miller.rateioconta.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.miller.rateioconta.domain.Moeda
import java.text.NumberFormat
import java.util.Locale

/** Idioma e país em uso pela interface (acompanha a troca de idioma do aparelho ou do app). */
@Composable
fun localidadeAtual(): Locale = LocalConfiguration.current.locales[0]

/** Valor em centavos na moeda e na pontuação do país em uso. */
@Composable
fun formatarMoeda(centavos: Long): String = Moeda.formatar(centavos, localidadeAtual())

/** Número inteiro com os dígitos e separadores do país em uso. */
@Composable
fun formatarNumero(numero: Int): String = NumberFormat.getIntegerInstance(localidadeAtual()).format(numero)
