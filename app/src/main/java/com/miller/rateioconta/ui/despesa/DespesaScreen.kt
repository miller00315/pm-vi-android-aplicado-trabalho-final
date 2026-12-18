package com.miller.rateioconta.ui.despesa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miller.rateioconta.R
import com.miller.rateioconta.domain.Moeda
import com.miller.rateioconta.model.Despesa
import com.miller.rateioconta.ui.TestTags
import com.miller.rateioconta.ui.TextoMensagem
import com.miller.rateioconta.ui.formatarMoeda
import com.miller.rateioconta.ui.localidadeAtual
import com.miller.rateioconta.ui.componentes.BotaoFesta
import com.miller.rateioconta.ui.componentes.CartaoFesta
import com.miller.rateioconta.ui.componentes.EstadoVazio
import com.miller.rateioconta.ui.componentes.IconeRedondo
import com.miller.rateioconta.ui.componentes.LinhaFesta
import com.miller.rateioconta.ui.componentes.TituloSecao
import com.miller.rateioconta.ui.theme.Chope
import com.miller.rateioconta.ui.theme.NeonRosa
import com.miller.rateioconta.ui.theme.NeonVerde

@Composable
fun DespesaScreen(viewModel: DespesaViewModel, modifier: Modifier = Modifier) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.carregar() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val localidade = localidadeAtual()
    val simbolo = Moeda.simbolo(localidade)
    val simboloAntes = Moeda.simboloAntesDoValor(localidade)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag(TestTags.LISTA_DESPESAS),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CartaoFesta(destaque = Chope) {
                Text(stringResource(R.string.despesa_titulo), style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = state.valor,
                    onValueChange = viewModel::alterarValor,
                    label = { Text(stringResource(R.string.despesa_valor)) },
                    prefix = if (simboloAntes) { { Text("$simbolo ") } } else null,
                    suffix = if (simboloAntes) null else { { Text(" $simbolo") } },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    textStyle = MaterialTheme.typography.headlineSmall,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestTags.CAMPO_VALOR)
                )
                OpcaoCompartilhada(state.compartilhada, viewModel::alterarCompartilhada)
                CampoQuemPaga(
                    pessoas = state.pessoas,
                    selecionada = state.quemPaga,
                    habilitado = !state.compartilhada,
                    onSelecionar = viewModel::selecionarQuemPaga
                )
                BotaoFesta(
                    texto = stringResource(R.string.despesa_botao),
                    onClick = viewModel::adicionar,
                    modifier = Modifier.testTag(TestTags.BOTAO_ADICIONAR)
                )
                TextoMensagem(state.mensagem)
            }
        }
        item {
            TituloSecao(
                titulo = stringResource(R.string.despesa_lista_titulo),
                selo = if (state.despesas.isEmpty()) null else formatarMoeda(state.totalCentavos)
            )
        }
        if (state.despesas.isEmpty()) {
            item {
                EstadoVazio(R.drawable.ic_chope, stringResource(R.string.despesa_lista_vazia))
            }
        }
        items(state.despesas, key = { it.id }) { despesa ->
            ItemDespesa(despesa, onRemover = { viewModel.remover(despesa.id) })
        }
    }
}

@Composable
private fun OpcaoCompartilhada(marcada: Boolean, onAlterar: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = marcada, role = Role.Checkbox, onValueChange = onAlterar)
            .testTag(TestTags.CHECK_COMPARTILHADA)
    ) {
        Checkbox(
            checked = marcada,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(checkedColor = NeonVerde, checkmarkColor = MaterialTheme.colorScheme.onTertiary)
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(stringResource(R.string.despesa_compartilhada), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.despesa_compartilhada_dica),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ItemDespesa(despesa: Despesa, onRemover: () -> Unit) {
    LinhaFesta(
        modifier = Modifier
            .semantics(mergeDescendants = true) {}
            .testTag(TestTags.ITEM_DESPESA)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)
        ) {
            if (despesa.compartilhada) {
                IconeRedondo(R.drawable.ic_pessoas, NeonVerde)
            } else {
                IconeRedondo(R.drawable.ic_drink, NeonRosa)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(formatarMoeda(despesa.valorCentavos), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (despesa.compartilhada) {
                        stringResource(R.string.despesa_item_compartilhada)
                    } else {
                        stringResource(R.string.despesa_item_especifica, despesa.pessoa.orEmpty())
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            IconButton(onClick = onRemover) {
                Icon(
                    painter = painterResource(R.drawable.ic_remover),
                    contentDescription = stringResource(R.string.despesa_remover),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoQuemPaga(
    pessoas: List<String>,
    selecionada: String?,
    habilitado: Boolean,
    onSelecionar: (String) -> Unit
) {
    var aberto by remember { mutableStateOf(false) }
    val expandido = aberto && habilitado

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { if (habilitado) aberto = it }
    ) {
        OutlinedTextField(
            value = selecionada.orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text(stringResource(R.string.despesa_quem_paga)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_drink), contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, habilitado)
                .fillMaxWidth()
                .testTag(TestTags.CAMPO_QUEM_PAGA)
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { aberto = false }) {
            pessoas.forEach { pessoa ->
                DropdownMenuItem(
                    text = { Text(pessoa) },
                    onClick = {
                        onSelecionar(pessoa)
                        aberto = false
                    },
                    modifier = Modifier.testTag(TestTags.OPCAO_QUEM_PAGA + pessoa)
                )
            }
        }
    }
}
