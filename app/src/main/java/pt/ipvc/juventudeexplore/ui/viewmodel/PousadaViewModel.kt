package pt.ipvc.juventudeexplore.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.model.Roteiro
import pt.ipvc.juventudeexplore.data.repository.FavoritosRepositorio
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio

// O que a Ficha da pousada e o Como chegar mostram
data class PousadaUiState(
    // true enquanto espera pelos dados
    val aCarregar: Boolean = true,
    // mensagem de erro (null = sem erro)
    val erro: String? = null,
    // a pousada aberta (null = nao existe)
    val pousada: Pousada? = null,
    // o roteiro a pe que comeca nesta pousada
    val roteiro: Roteiro? = null,
    // CP4: se a pousada esta nos favoritos (guardado no Room)
    val favorito: Boolean = false
)

// ViewModel da Ficha da pousada e do Como chegar (cada ecra tem o seu).
// SavedStateHandle: traz os argumentos da rota, aqui o "id" de "pousada/{id}".
// CP4: AndroidViewModel da acesso a Application, que e preciso para abrir a base de dados.
class PousadaViewModel(
    aplicacao: Application,
    estadoGuardado: SavedStateHandle
) : AndroidViewModel(aplicacao) {

    private val repositorio = JuventudeRepositorio.instancia
    private val favoritos = FavoritosRepositorio.obter(aplicacao)
    private val pousadaId: Int = estadoGuardado["id"] ?: 0

    private val _uiState = MutableStateFlow(PousadaUiState())
    val uiState: StateFlow<PousadaUiState> = _uiState.asStateFlow()

    init {
        carregar()
        // CP4: fica a observar a tabela dos favoritos; quando muda, o coracao muda sozinho
        viewModelScope.launch {
            favoritos.eFavorito(pousadaId).collect { eFavorito ->
                _uiState.update { it.copy(favorito = eFavorito) }
            }
        }
    }

    // Pede ao repositorio as pousadas (o pedido ao Firestore e feito la) e procura a pousada pelo id
    fun carregar() {
        _uiState.update { it.copy(aCarregar = true, erro = null) }
        viewModelScope.launch {
            val erro = repositorio.carregarPousadas()          // null = correu bem
            val pousada = repositorio.pousada(pousadaId)
            _uiState.update {
                it.copy(
                    aCarregar = false,
                    erro = erro,
                    pousada = pousada,
                    roteiro = pousada?.let { p -> repositorio.roteiroDaPousada(p.id) }
                )
            }
        }
    }

    // CP4: carregar no coracao. Grava no Room; o estado muda pelo collect de cima.
    fun mudarFavorito() {
        val novo = !_uiState.value.favorito
        viewModelScope.launch {
            favoritos.mudarFavorito(pousadaId, novo)
        }
    }
}
