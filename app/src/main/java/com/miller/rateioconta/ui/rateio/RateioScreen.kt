package com.miller.rateioconta.ui.rateio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miller.rateioconta.R
import com.miller.rateioconta.model.ValorPorPessoa
import com.miller.rateioconta.ui.TestTags
import com.miller.rateioconta.ui.formatarMoeda
import com.miller.rateioconta.ui.componentes.Avatar
import com.miller.rateioconta.ui.componentes.CartaoFesta
import com.miller.rateioconta.ui.componentes.EstadoVazio
import com.miller.rateioconta.ui.componentes.LinhaFesta
import com.miller.rateioconta.ui.componentes.TextoNeon
import com.miller.rateioconta.ui.componentes.TituloSecao
import com.miller.rateioconta.ui.theme.NeonRosa

@Composable
fun RateioScreen(viewModel: RateioViewModel, modifier: Modifier = Modifier) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.carregar() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmarNovo by rememberSaveable { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        if (state.valores.isEmpty()) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                EstadoVazio(R.drawable.ic_comanda, stringResource(R.string.rateio_vazio))
            }
        } else {
            CartaoFesta(destaque = NeonRosa) {
                Text(
                    text = stringResource(R.string.rateio_total_titulo),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge
                )
                TextoNeon(
                    texto = formatarMoeda(state.totalCentavos),
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.testTag(TestTags.TOTAL_RATEIO)
                )
                Text(
                    text = pluralStringResource(R.plurals.rateio_pessoas, state.valores.size, state.valores.size),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TituloSecao(stringResource(R.string.rateio_lista_titulo))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag(TestTags.LISTA_RATEIO)
            ) {
                items(state.valores, key = { it.nome }) { item -> ItemRateio(item) }
            }
        }
        OutlinedButton(
            onClick = { confirmarNovo = true },
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, NeonRosa.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRosa),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag(TestTags.BOTAO_NOVO_RATEIO)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_novo),
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(20.dp)
            )
            Text(stringResource(R.string.rateio_novo), style = MaterialTheme.typography.labelLarge)
        }
    }

    if (confirmarNovo) {
        AlertDialog(
            onDismissRequest = { confirmarNovo = false },
            title = { Text(stringResource(R.string.rateio_novo_titulo)) },
            text = { Text(stringResource(R.string.rateio_novo_mensagem)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmarNovo = false
                    viewModel.iniciarNovoRateio()
                }) { Text(stringResource(R.string.confirmar)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarNovo = false }) { Text(stringResource(R.string.cancelar)) }
            }
        )
    }
}

@Composable
private fun ItemRateio(item: ValorPorPessoa) {
    LinhaFesta(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Avatar(item.nome)
            Text(
                text = item.nome,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatarMoeda(item.valorCentavos),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
