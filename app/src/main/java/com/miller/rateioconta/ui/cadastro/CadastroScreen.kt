package com.miller.rateioconta.ui.cadastro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miller.rateioconta.R
import com.miller.rateioconta.ui.TestTags
import com.miller.rateioconta.ui.TextoMensagem
import com.miller.rateioconta.ui.formatarNumero
import com.miller.rateioconta.ui.componentes.Avatar
import com.miller.rateioconta.ui.componentes.BotaoFesta
import com.miller.rateioconta.ui.componentes.CartaoFesta
import com.miller.rateioconta.ui.componentes.EstadoVazio
import com.miller.rateioconta.ui.componentes.LinhaFesta
import com.miller.rateioconta.ui.componentes.TituloSecao
import com.miller.rateioconta.ui.theme.NeonVerde

@Composable
fun CadastroScreen(viewModel: CadastroViewModel, modifier: Modifier = Modifier) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.carregar() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CadastroContent(
        state = state,
        onNomeChange = viewModel::alterarNome,
        onSugestao = viewModel::selecionarSugestao,
        onCadastrar = viewModel::cadastrar,
        modifier = modifier
    )
}

@Composable
private fun CadastroContent(
    state: CadastroUiState,
    onNomeChange: (String) -> Unit,
    onSugestao: (String) -> Unit,
    onCadastrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag(TestTags.LISTA_PESSOAS),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CartaoFesta(destaque = NeonVerde) {
                Text(stringResource(R.string.cadastro_titulo), style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = stringResource(R.string.cadastro_dica),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                CampoNome(state, onNomeChange, onSugestao, onCadastrar)
                TextoMensagem(state.mensagem)
            }
        }
        item {
            TituloSecao(
                titulo = stringResource(R.string.cadastro_lista_titulo),
                selo = if (state.pessoas.isEmpty()) null else formatarNumero(state.pessoas.size)
            )
        }
        if (state.pessoas.isEmpty()) {
            item {
                EstadoVazio(R.drawable.ic_pessoas, stringResource(R.string.cadastro_lista_vazia))
            }
        }
        items(state.pessoas, key = { it }) { pessoa ->
            LinhaFesta {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Avatar(pessoa)
                    Text(pessoa, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoNome(
    state: CadastroUiState,
    onNomeChange: (String) -> Unit,
    onSugestao: (String) -> Unit,
    onCadastrar: () -> Unit
) {
    var sugestoesAbertas by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = sugestoesAbertas && state.sugestoes.isNotEmpty(),
        onExpandedChange = { sugestoesAbertas = it }
    ) {
        OutlinedTextField(
            value = state.nome,
            onValueChange = {
                onNomeChange(it)
                sugestoesAbertas = true
            },
            label = { Text(stringResource(R.string.cadastro_nome)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_pessoas), contentDescription = null) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onCadastrar() }),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                .fillMaxWidth()
                .testTag(TestTags.CAMPO_NOME)
        )
        ExposedDropdownMenu(
            expanded = sugestoesAbertas && state.sugestoes.isNotEmpty(),
            onDismissRequest = { sugestoesAbertas = false }
        ) {
            state.sugestoes.forEach { sugestao ->
                DropdownMenuItem(
                    text = { Text(sugestao) },
                    leadingIcon = { Avatar(sugestao) },
                    onClick = {
                        onSugestao(sugestao)
                        sugestoesAbertas = false
                    },
                    modifier = Modifier.testTag(TestTags.SUGESTAO + sugestao)
                )
            }
        }
    }
    BotaoFesta(
        texto = stringResource(R.string.cadastro_botao),
        onClick = {
            sugestoesAbertas = false
            onCadastrar()
        },
        modifier = Modifier.testTag(TestTags.BOTAO_CADASTRAR)
    )
}
