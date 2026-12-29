package pt.ipvc.juventudeexplore.ui.navigation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pt.ipvc.juventudeexplore.R
import pt.ipvc.juventudeexplore.ui.components.ACarregar
import pt.ipvc.juventudeexplore.ui.components.ErroCarregamento
import pt.ipvc.juventudeexplore.ui.screens.explorar.ExplorarScreen
import pt.ipvc.juventudeexplore.ui.screens.mapa.MapaScreen
import pt.ipvc.juventudeexplore.ui.screens.perfil.ContaScreen
import pt.ipvc.juventudeexplore.ui.screens.passaporte.PassaporteScreen
import pt.ipvc.juventudeexplore.ui.screens.perfil.PerfilScreen
import pt.ipvc.juventudeexplore.ui.screens.pousada.ComoChegarScreen
import pt.ipvc.juventudeexplore.ui.screens.pousada.PousadaDetalheScreen
import pt.ipvc.juventudeexplore.ui.screens.reservas.ReservaScreen
import pt.ipvc.juventudeexplore.ui.screens.reservas.ReservasScreen
import pt.ipvc.juventudeexplore.ui.screens.roteiros.RoteiroDetalheScreen
import pt.ipvc.juventudeexplore.ui.screens.roteiros.RoteirosScreen
import pt.ipvc.juventudeexplore.ui.theme.Azul
import pt.ipvc.juventudeexplore.ui.theme.Branco
import pt.ipvc.juventudeexplore.ui.theme.Cinzento
import pt.ipvc.juventudeexplore.ui.viewmodel.ExplorarViewModel
import pt.ipvc.juventudeexplore.ui.viewmodel.MapaViewModel
import pt.ipvc.juventudeexplore.ui.viewmodel.PassaporteViewModel
import pt.ipvc.juventudeexplore.ui.viewmodel.PerfilViewModel
import pt.ipvc.juventudeexplore.ui.viewmodel.PousadaViewModel
import pt.ipvc.juventudeexplore.ui.viewmodel.ReservaViewModel
import pt.ipvc.juventudeexplore.ui.viewmodel.ReservasViewModel
import pt.ipvc.juventudeexplore.ui.viewmodel.RoteiroViewModel
import pt.ipvc.juventudeexplore.ui.viewmodel.RoteirosViewModel

private data class ItemMenu(val rota: String, val titulo: Int, val icone: ImageVector)

/** Os 5 separadores da barra de baixo. */
private val itensMenu = listOf(
    ItemMenu(Rotas.EXPLORAR, R.string.menu_explorar, Icons.Outlined.Home),
    ItemMenu(Rotas.MAPA, R.string.menu_mapa, Icons.Outlined.Map),
    ItemMenu(Rotas.ROTEIROS, R.string.menu_roteiros, Icons.AutoMirrored.Outlined.DirectionsWalk),
    ItemMenu(Rotas.RESERVAS, R.string.menu_reservas, Icons.Outlined.DateRange),
    ItemMenu(Rotas.PERFIL, R.string.menu_perfil, Icons.Outlined.Person)
)

/**
 * Volta ao ecrã anterior. Só funciona quando o ecrã atual já acabou de abrir: assim, carregar
 * duas vezes seguidas em "voltar" não fecha dois ecrãs de uma vez.
 */
private fun NavHostController.voltar() {
    val atual = currentBackStackEntry ?: return
    if (atual.lifecycle.currentState == Lifecycle.State.RESUMED && previousBackStackEntry != null) {
        popBackStack()
    }
}

/** Navega para um separador da barra de baixo sem empilhar ecrãs repetidos. */
private fun NavHostController.irParaSeparador(rota: String) {
    navigate(rota) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * CP4: prepara o pedido de permissao de localizacao (a janela "Permitir que a app aceda a
 * localizacao?"). Devolve a funcao que abre essa janela; a resposta chega a [onResposta].
 */
@Composable
private fun lembrarPedidoLocalizacao(onResposta: (Boolean) -> Unit): () -> Unit {
    val pedido = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { respostas ->
        onResposta(respostas.values.any { it })
    }
    return {
        pedido.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
}

@Composable
fun JuventudeExploreApp() {
    val navController = rememberNavController()
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route

    Scaffold(
        // Cada ecrã trata da barra de estado (para o cabeçalho e as fotos ficarem por baixo dela)
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // A barra de baixo só aparece nos 5 ecrãs principais
            if (itensMenu.any { it.rota == rotaAtual }) {
                NavigationBar(containerColor = Branco) {
                    itensMenu.forEach { item ->
                        val selecionado = rotaAtual == item.rota
                        NavigationBarItem(
                            selected = selecionado,
                            onClick = { navController.irParaSeparador(item.rota) },
                            icon = { Icon(item.icone, contentDescription = null) },
                            label = {
                                Text(stringResource(item.titulo), fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Normal)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Azul,
                                selectedTextColor = Azul,
                                unselectedIconColor = Cinzento,
                                unselectedTextColor = Cinzento,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Rotas.EXPLORAR,
            modifier = Modifier.padding(padding)
        ) {
            // ---------- Separadores da barra de baixo ----------
            // CP3: cada ecra tem o seu ViewModel. O viewModel() dentro de cada
            // composable(...) fica ligado a esse ecra (a entrada da navegacao).
            composable(Rotas.EXPLORAR) {
                val vm: ExplorarViewModel = viewModel()
                val estado by vm.uiState.collectAsState()
                // CP4: a localizacao so esta ligada enquanto este ecra esta aberto
                val pedirLocalizacao = lembrarPedidoLocalizacao { concedida -> if (concedida) vm.ligarLocalizacao() }
                DisposableEffect(Unit) {
                    vm.ligarLocalizacao()
                    onDispose { vm.desligarLocalizacao() }
                }
                ExplorarScreen(
                    aCarregar = estado.aCarregar,
                    erro = estado.erro,
                    onTentarDeNovo = { vm.carregar() },
                    pousadas = estado.pousadas,
                    pesquisa = estado.pesquisa,
                    filtro = estado.filtro,
                    onPesquisa = { vm.mudarPesquisa(it) },
                    onFiltro = { vm.mudarFiltro(it) },
                    onAbrirPousada = { navController.navigate(Rotas.pousada(it)) },
                    onReservar = { navController.navigate(Rotas.reserva(it)) },
                    onVerMapa = { navController.irParaSeparador(Rotas.MAPA) },
                    distancias = estado.distancias,
                    onUsarLocalizacao = { if (vm.precisaPermissao()) pedirLocalizacao() else vm.ligarLocalizacao() }
                )
            }
            composable(Rotas.MAPA) {
                val vm: MapaViewModel = viewModel()
                val estado by vm.uiState.collectAsState()
                val pedirLocalizacao = lembrarPedidoLocalizacao { concedida -> if (concedida) vm.ligarLocalizacao() }
                DisposableEffect(Unit) {
                    vm.ligarLocalizacao()
                    onDispose { vm.desligarLocalizacao() }
                }
                MapaScreen(
                    aCarregar = estado.aCarregar,
                    erro = estado.erro,
                    onTentarDeNovo = { vm.carregar() },
                    pousadas = estado.pousadas,
                    roteiros = estado.roteiros,
                    pesquisa = estado.pesquisa,
                    onPesquisa = { vm.mudarPesquisa(it) },
                    onAbrirPousada = { navController.navigate(Rotas.pousada(it)) },
                    onReservar = { navController.navigate(Rotas.reserva(it)) },
                    onVerLista = { navController.irParaSeparador(Rotas.EXPLORAR) },
                    posicao = estado.posicao,
                    onMinhaPosicao = { if (vm.precisaPermissao()) pedirLocalizacao() else vm.ligarLocalizacao() }
                )
            }
            composable(Rotas.ROTEIROS) {
                val vm: RoteirosViewModel = viewModel()
                val estado by vm.uiState.collectAsState()
                RoteirosScreen(
                    roteiros = estado.roteiros,
                    regioes = estado.regioes,
                    regiao = estado.regiao,
                    onRegiao = { vm.mudarRegiao(it) },
                    onAbrirRoteiro = { navController.navigate(Rotas.roteiro(it)) }
                )
            }
            composable(Rotas.RESERVAS) {
                // CP4: as reservas vem do Room, pelo ReservasViewModel
                val vm: ReservasViewModel = viewModel()
                val estado by vm.uiState.collectAsState()
                ReservasScreen(
                    reservas = estado.reservas,
                    onAbrirPousada = { navController.navigate(Rotas.pousada(it)) },
                    onCancelar = { vm.cancelar(it) },
                    onExplorar = { navController.irParaSeparador(Rotas.EXPLORAR) }
                )
            }
            composable(Rotas.PERFIL) {
                // CP4: favoritas (Room) e sessao vem do PerfilViewModel
                val vm: PerfilViewModel = viewModel()
                val estado by vm.uiState.collectAsState()
                // Sempre que o Perfil aparece (ex.: ao voltar da Conta), le de novo quem tem sessao
                LaunchedEffect(Unit) { vm.atualizarSessao() }
                PerfilScreen(
                    nomeSessao = estado.nomeSessao,
                    favoritas = estado.favoritas,
                    onAbrirPousada = { navController.navigate(Rotas.pousada(it)) },
                    onReservar = { navController.navigate(Rotas.reserva(it)) },
                    onEntrar = { navController.navigate(Rotas.CONTA) },
                    onPassaporte = { navController.navigate(Rotas.PASSAPORTE) }
                )
            }

            // ---------- Ecrãs abertos a partir dos separadores ----------
            composable(Rotas.CONTA) {
                ContaScreen(onVoltar = { navController.voltar() })
            }
            // Extra: passaporte dos roteiros (carimbos guardados no Room)
            composable(Rotas.PASSAPORTE) {
                val vm: PassaporteViewModel = viewModel()
                val estado by vm.uiState.collectAsState()
                PassaporteScreen(
                    roteiros = estado.roteiros,
                    carimbos = estado.carimbos,
                    pontos = estado.pontos,
                    onAbrirRoteiro = { navController.navigate(Rotas.roteiro(it)) },
                    onVoltar = { navController.voltar() }
                )
            }
            composable(
                Rotas.POUSADA,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                // CP3: cada ecra tem o seu ViewModel; o "id" da rota chega-lhe pelo SavedStateHandle
                val vmPousada: PousadaViewModel = viewModel()
                val estadoPousada by vmPousada.uiState.collectAsState()
                val erroPousada = estadoPousada.erro
                when {
                    estadoPousada.aCarregar -> ACarregar("A carregar a pousada...", Modifier.statusBarsPadding())
                    erroPousada != null -> ErroCarregamento(erroPousada, { vmPousada.carregar() }, Modifier.statusBarsPadding())
                    else -> PousadaDetalheScreen(
                        pousada = estadoPousada.pousada,
                        roteiro = estadoPousada.roteiro,
                        favorito = estadoPousada.favorito,
                        onFavorito = { vmPousada.mudarFavorito() },
                        onVoltar = { navController.voltar() },
                        onComoChegar = { navController.navigate(Rotas.comoChegar(it)) },
                        onAbrirRoteiro = { navController.navigate(Rotas.roteiro(it)) },
                        onReservar = { navController.navigate(Rotas.reserva(it)) }
                    )
                }
            }
            composable(
                Rotas.RESERVA,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                // CP4: o ReservaViewModel recebe o "id" pelo SavedStateHandle e grava no Room
                val vm: ReservaViewModel = viewModel()
                val estado by vm.uiState.collectAsState()
                ReservaScreen(
                    pousada = estado.pousada,
                    entrada = estado.entrada,
                    saida = estado.saida,
                    tipo = estado.tipo,
                    nome = estado.nome,
                    email = estado.email,
                    erro = estado.erro,
                    aGravar = estado.aGravar,
                    reservaConfirmada = estado.confirmada,
                    onTipo = { vm.mudarTipo(it) },
                    onNome = { vm.mudarNome(it) },
                    onEmail = { vm.mudarEmail(it) },
                    onConfirmar = { vm.confirmar() },
                    onVoltar = { navController.voltar() },
                    onVerReservas = { navController.irParaSeparador(Rotas.RESERVAS) }
                )
            }
            composable(
                Rotas.COMO_CHEGAR,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                val vmPousada: PousadaViewModel = viewModel()
                val estadoPousada by vmPousada.uiState.collectAsState()
                val erroPousada = estadoPousada.erro
                when {
                    estadoPousada.aCarregar -> ACarregar("A carregar...", Modifier.statusBarsPadding())
                    erroPousada != null -> ErroCarregamento(erroPousada, { vmPousada.carregar() }, Modifier.statusBarsPadding())
                    else -> ComoChegarScreen(
                        pousada = estadoPousada.pousada,
                        onVoltar = { navController.voltar() }
                    )
                }
            }
            composable(
                Rotas.ROTEIRO,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                // CP4: bussola e localizacao no Roteiro a pe (RoteiroViewModel)
                val vm: RoteiroViewModel = viewModel()
                val estado by vm.uiState.collectAsState()
                val pedirLocalizacao = lembrarPedidoLocalizacao { concedida -> if (concedida) vm.ligarSensores() }
                // Os sensores so estao ligados enquanto este ecra esta aberto
                DisposableEffect(Unit) {
                    vm.ligarSensores()
                    onDispose { vm.desligarSensores() }
                }
                RoteiroDetalheScreen(
                    roteiro = estado.roteiro,
                    pousada = estado.pousada,
                    paragem = estado.paragem,
                    anguloSeta = estado.anguloSeta,
                    distanciaKm = estado.distanciaKm,
                    temBussola = estado.temBussola,
                    temPosicao = estado.posicao != null,
                    onEscolherParagem = { vm.escolherParagem(it) },
                    onUsarLocalizacao = { if (vm.precisaPermissao()) pedirLocalizacao() else vm.ligarSensores() },
                    onVoltar = { navController.voltar() },
                    carimboGanho = estado.carimboGanho
                )
            }
        }
    }
}