package pt.ipvc.juventudeexplore.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.data.model.Roteiro
import pt.ipvc.juventudeexplore.data.repository.CarimbosRepositorio
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio

// Um roteiro no passaporte: que pontos ja tem carimbo
data class RoteiroNoPassaporte(
    val roteiro: Roteiro,
    // um valor por ponto do roteiro: true = carimbado
    val carimbados: List<Boolean>
) {
    val total: Int get() = carimbados.count { it }
    val completo: Boolean get() = carimbados.isNotEmpty() && carimbados.all { it }
}

// O que o ecra Passaporte mostra
data class PassaporteUiState(
    val roteiros: List<RoteiroNoPassaporte> = emptyList()
) {
    val carimbos: Int get() = roteiros.sumOf { it.total }
    val pontos: Int get() = roteiros.sumOf { it.carimbados.size }
}

// Extra: ViewModel do ecra Passaporte. Junta os roteiros com os carimbos guardados no Room.
class PassaporteViewModel(aplicacao: Application) : AndroidViewModel(aplicacao) {

    private val repositorio = JuventudeRepositorio.instancia
    private val carimbos = CarimbosRepositorio.obter(aplicacao)

    private val _uiState = MutableStateFlow(PassaporteUiState())
    val uiState: StateFlow<PassaporteUiState> = _uiState.asStateFlow()

    init {
        // Sempre que se ganha um carimbo, o passaporte atualiza-se sozinho
        viewModelScope.launch {
            carimbos.carimbos().collect { lista ->
                val ganhos = lista.map { it.roteiroId to it.ponto }.toSet()
                val roteiros = repositorio.roteiros().map { roteiro ->
                    RoteiroNoPassaporte(
                        roteiro = roteiro,
                        carimbados = roteiro.pontos.indices.map { ponto -> (roteiro.id to ponto) in ganhos }
                    )
                }
                _uiState.update { it.copy(roteiros = roteiros) }
            }
        }
    }
}
