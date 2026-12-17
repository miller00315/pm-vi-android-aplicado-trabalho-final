package com.miller.rateioconta.ui.menu

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.miller.rateioconta.R
import com.miller.rateioconta.ui.TestTags
import com.miller.rateioconta.ui.componentes.FundoFesta
import com.miller.rateioconta.ui.componentes.IconeRedondo
import com.miller.rateioconta.ui.componentes.TextoNeon
import com.miller.rateioconta.ui.theme.Chope
import com.miller.rateioconta.ui.theme.NeonRosa
import com.miller.rateioconta.ui.theme.NeonVerde
import com.miller.rateioconta.ui.theme.RateioContaTheme

@Composable
fun MenuScreen(
    onCadastro: () -> Unit,
    onDespesas: () -> Unit,
    onRateio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brinde),
            contentDescription = null,
            modifier = Modifier.size(128.dp)
        )
        TextoNeon(
            texto = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.menu_subtitulo),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        CartaoMenu(
            icone = R.drawable.ic_pessoas,
            titulo = R.string.menu_cadastro,
            descricao = R.string.menu_cadastro_descricao,
            cor = NeonVerde,
            tag = TestTags.MENU_CADASTRO,
            onClick = onCadastro
        )
        CartaoMenu(
            icone = R.drawable.ic_chope,
            titulo = R.string.menu_despesas,
            descricao = R.string.menu_despesas_descricao,
            cor = Chope,
            tag = TestTags.MENU_DESPESAS,
            onClick = onDespesas
        )
        CartaoMenu(
            icone = R.drawable.ic_comanda,
            titulo = R.string.menu_rateio,
            descricao = R.string.menu_rateio_descricao,
            cor = NeonRosa,
            tag = TestTags.MENU_RATEIO,
            onClick = onRateio
        )
    }
}

@Composable
private fun CartaoMenu(
    @DrawableRes icone: Int,
    @StringRes titulo: Int,
    @StringRes descricao: Int,
    cor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, cor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(18.dp)
        ) {
            IconeRedondo(icone, cor, tamanho = 52)
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(titulo), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(descricao),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_avancar),
                contentDescription = null,
                tint = cor
            )
        }
    }
}

@Preview
@Composable
private fun MenuScreenPreview() {
    RateioContaTheme {
        FundoFesta {
            MenuScreen(onCadastro = {}, onDespesas = {}, onRateio = {})
        }
    }
}
