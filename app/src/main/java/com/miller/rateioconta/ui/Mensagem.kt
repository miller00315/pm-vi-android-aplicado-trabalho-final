package com.miller.rateioconta.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

data class Mensagem(
    @param:StringRes val texto: Int,
    val argumentos: List<String> = emptyList(),
    val erro: Boolean = false
)

@Composable
fun TextoMensagem(mensagem: Mensagem?, modifier: Modifier = Modifier) {
    if (mensagem == null) return
    val cor = if (mensagem.erro) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
    Text(
        text = stringResource(mensagem.texto, *mensagem.argumentos.toTypedArray()),
        color = cor,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
            .fillMaxWidth()
            .background(cor.copy(alpha = 0.12f), MaterialTheme.shapes.small)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(TestTags.MENSAGEM)
    )
}
