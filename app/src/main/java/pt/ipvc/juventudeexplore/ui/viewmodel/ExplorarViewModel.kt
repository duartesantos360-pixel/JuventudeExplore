package pt.ipvc.juventudeexplore.ui.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.R
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio

// Filtros por cima da lista de pousadas
enum class Filtro(@StringRes val titulo: Int) {
    TODAS(R.string.filtro_todas),
    MAIS_BARATAS(R.string.filtro_baratas),
    ACESSIVEIS(R.string.filtro_acessiveis)
}

// O que o ecra Explorar mostra
data class ExplorarUiState(
    // true enquanto as pousadas estao a vir do Firestore
    val aCarregar: Boolean = true,
    // mensagem de erro (null = sem erro)
    val erro: String? = null,
    // texto escrito na pesquisa
    val pesquisa: String = "",
    // filtro escolhido
    val filtro: Filtro = Filtro.TODAS,
    // pousadas ja filtradas
    val pousadas: List<Pousada> = emptyList()
)

// ViewModel do ecra Explorar
class ExplorarViewModel : ViewModel() {

    // A mesma instancia do repositorio para a app toda (feito pelo Mota)
    private val repositorio = JuventudeRepositorio.instancia

    private val _uiState = MutableStateFlow(ExplorarUiState())
    val uiState: StateFlow<ExplorarUiState> = _uiState.asStateFlow()

    init {
        carregar()
    }

    // Vai buscar as pousadas ao Firestore (tambem e o botao "Tentar outra vez")
    fun carregar() {
        _uiState.update { it.copy(aCarregar = true, erro = null) }
        // viewModelScope: espera pelo repositorio numa corrotina, sem bloquear o ecra
        viewModelScope.launch {
            // O pedido ao Firestore e feito no repositorio; aqui so se recebe o resultado
            val erro = repositorio.carregarPousadas()     // null = correu bem
            _uiState.update { it.copy(aCarregar = false, erro = erro) }
            atualizarLista()
        }
    }

    fun mudarPesquisa(texto: String) {
        _uiState.update { it.copy(pesquisa = texto) }
        atualizarLista()
    }

    fun mudarFiltro(filtro: Filtro) {
        _uiState.update { it.copy(filtro = filtro) }
        atualizarLista()
    }

    // Aplica a pesquisa (cidade ou nome) e o filtro a lista do repositorio
    private fun atualizarLista() {
        val estado = _uiState.value
        val texto = estado.pesquisa.trim()
        val encontradas = repositorio.pousadas().filter {
            texto.isBlank() ||
                it.cidade.contains(texto, ignoreCase = true) ||
                it.nome.contains(texto, ignoreCase = true)
        }
        val pousadas = when (estado.filtro) {
            Filtro.TODAS -> encontradas
            Filtro.MAIS_BARATAS -> encontradas.sortedBy { it.precos.desde }
            Filtro.ACESSIVEIS -> encontradas.filter { it.acessivel }
        }
        _uiState.update { it.copy(pousadas = pousadas) }
    }
}
