package com.miller.rateioconta.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.miller.rateioconta.R
import com.miller.rateioconta.data.RateioRepository
import com.miller.rateioconta.ui.cadastro.CadastroScreen
import com.miller.rateioconta.ui.cadastro.CadastroViewModel
import com.miller.rateioconta.ui.componentes.FundoFesta
import com.miller.rateioconta.ui.despesa.DespesaScreen
import com.miller.rateioconta.ui.despesa.DespesaViewModel
import com.miller.rateioconta.ui.menu.MenuScreen
import com.miller.rateioconta.ui.rateio.RateioScreen
import com.miller.rateioconta.ui.rateio.RateioViewModel

/** Em tablets o conteúdo fica centralizado com esta largura máxima. */
private val LARGURA_MAXIMA = 640.dp

enum class Tela(@param:StringRes val titulo: Int) {
    Menu(R.string.app_name),
    Cadastro(R.string.menu_cadastro),
    Despesas(R.string.menu_despesas),
    Rateio(R.string.menu_rateio)
}

@Composable
fun RateioApp(
    repository: RateioRepository,
    navController: NavHostController = rememberNavController()
) {
    val entradaAtual by navController.currentBackStackEntryAsState()
    val telaAtual = Tela.entries.find { it.name == entradaAtual?.destination?.route } ?: Tela.Menu

    FundoFesta {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = { BarraSuperior(telaAtual, onVoltar = { navController.navigateUp() }) }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Tela.Menu.name,
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .wrapContentWidth(Alignment.CenterHorizontally)
                    .widthIn(max = LARGURA_MAXIMA)
            ) {
                composable(Tela.Menu.name) {
                    MenuScreen(
                        onCadastro = { navController.navigate(Tela.Cadastro.name) },
                        onDespesas = { navController.navigate(Tela.Despesas.name) },
                        onRateio = { navController.navigate(Tela.Rateio.name) }
                    )
                }
                composable(Tela.Cadastro.name) {
                    CadastroScreen(
                        viewModel(factory = viewModelFactory { initializer { CadastroViewModel(repository) } })
                    )
                }
                composable(Tela.Despesas.name) {
                    DespesaScreen(
                        viewModel(factory = viewModelFactory { initializer { DespesaViewModel(repository) } })
                    )
                }
                composable(Tela.Rateio.name) {
                    RateioScreen(
                        viewModel(factory = viewModelFactory { initializer { RateioViewModel(repository) } })
                    )
                }
            }
        }
    }
}

/** Barra transparente sobre o fundo; no menu o título fica no destaque da própria tela. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraSuperior(telaAtual: Tela, onVoltar: () -> Unit) {
    TopAppBar(
        title = {
            if (telaAtual != Tela.Menu) Text(stringResource(telaAtual.titulo))
        },
        navigationIcon = {
            if (telaAtual != Tela.Menu) {
                IconButton(onClick = onVoltar) {
                    Icon(
                        painter = painterResource(R.drawable.ic_voltar),
                        contentDescription = stringResource(R.string.voltar)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}
