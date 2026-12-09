package pt.ipvc.juventudeexplore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.data.model.Regiao
import pt.ipvc.juventudeexplore.data.model.Roteiro
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio

// O que o ecra Roteiros mostra
data class RoteirosUiState(
    // regiao escolhida (null = todas)
    val regiao: Regiao? = null,
    // regioes que tem roteiros (para os botoes)
    val regioes: List<Regiao> = emptyList(),
    // roteiros da regiao escolhida
    val roteiros: List<Roteiro> = emptyList()
)

// ViewModel do ecra Roteiros
class RoteirosViewModel : ViewModel() {

    private val repositorio = JuventudeRepositorio.instancia

    private val _uiState = MutableStateFlow(RoteirosUiState())
    val uiState: StateFlow<RoteirosUiState> = _uiState.asStateFlow()

    init {
        atualizarLista()
        // A regiao de um roteiro vem da pousada: pede ao repositorio as pousadas
        // e volta a calcular. Se falhar, ficam os dados que ja ha.
        viewModelScope.launch {
            repositorio.carregarPousadas()
            atualizarLista()
        }
    }

    fun mudarRegiao(regiao: Regiao?) {
        _uiState.update { it.copy(regiao = regiao) }
        atualizarLista()
    }

    private fun atualizarLista() {
        val escolhida = _uiState.value.regiao
        val todos = repositorio.roteiros()
        val regiaoDoRoteiro = { pousadaId: Int -> repositorio.pousada(pousadaId)?.regiao }
        val regioes = Regiao.entries.filter { r -> todos.any { regiaoDoRoteiro(it.pousadaId) == r } }
        val roteiros = todos.filter { escolhida == null || regiaoDoRoteiro(it.pousadaId) == escolhida }
        _uiState.update { it.copy(regioes = regioes, roteiros = roteiros) }
    }
}
