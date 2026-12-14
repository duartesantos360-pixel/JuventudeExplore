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
import pt.ipvc.juventudeexplore.data.local.ReservaEntidade
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio
import pt.ipvc.juventudeexplore.data.repository.ReservasRepositorio

// Uma reserva guardada mais a pousada a que pertence (para mostrar o nome)
data class ReservaComPousada(
    val reserva: ReservaEntidade,
    val pousada: Pousada?
)

// O que o ecra "As minhas reservas" mostra
data class ReservasUiState(
    val reservas: List<ReservaComPousada> = emptyList()
)

// CP4: ViewModel do ecra Reservas. Le as reservas guardadas no Room.
class ReservasViewModel(aplicacao: Application) : AndroidViewModel(aplicacao) {

    private val repositorio = JuventudeRepositorio.instancia
    private val reservas = ReservasRepositorio.obter(aplicacao)

    private val _uiState = MutableStateFlow(ReservasUiState())
    val uiState: StateFlow<ReservasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { repositorio.carregarPousadas() }
        // Sempre que se grava ou cancela uma reserva, a lista atualiza-se sozinha
        viewModelScope.launch {
            combine(reservas.reservas(), repositorio.listaPousadas) { lista, pousadas ->
                lista.map { r -> ReservaComPousada(r, pousadas.find { it.id == r.pousadaId }) }
            }.collect { lista ->
                _uiState.update { it.copy(reservas = lista) }
            }
        }
    }

    fun cancelar(id: Long) {
        viewModelScope.launch { reservas.cancelar(id) }
    }
}
