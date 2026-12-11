package pt.ipvc.juventudeexplore.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.repository.ContaRepositorio
import pt.ipvc.juventudeexplore.data.repository.FavoritosRepositorio
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio

// O que o ecra Perfil mostra
data class PerfilUiState(
    // nome (ou email) de quem tem sessao iniciada; null = sem sessao
    val nomeSessao: String? = null,
    // pousadas marcadas com o coracao (guardadas no Room)
    val favoritas: List<Pousada> = emptyList()
)

// CP4: ViewModel do ecra Perfil.
// Junta os numeros guardados no Room com as pousadas do repositorio.
class PerfilViewModel(aplicacao: Application) : AndroidViewModel(aplicacao) {

    private val repositorio = JuventudeRepositorio.instancia
    private val favoritos = FavoritosRepositorio.obter(aplicacao)
    private val conta = ContaRepositorio()

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    init {
        // As pousadas vem do Firestore (pedido feito no repositorio)
        viewModelScope.launch { repositorio.carregarPousadas() }

        // combine: sempre que mudam os favoritos (Room) ou as pousadas (Firestore),
        // volta a calcular a lista de favoritas
        viewModelScope.launch {
            combine(favoritos.idsFavoritos(), repositorio.listaPousadas) { ids, pousadas ->
                ids.mapNotNull { id -> pousadas.find { it.id == id } }
            }.collect { lista ->
                _uiState.update { it.copy(favoritas = lista) }
            }
        }
        atualizarSessao()
    }

    // Le quem tem sessao iniciada (chamado sempre que o Perfil aparece,
    // por exemplo ao voltar do ecra Conta depois de entrar ou sair)
    fun atualizarSessao() {
        _uiState.update { it.copy(nomeSessao = conta.nomeAtual() ?: conta.emailAtual()) }
    }
}
