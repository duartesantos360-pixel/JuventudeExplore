package pt.ipvc.juventudeexplore.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.data.dispositivo.LocalizacaoRepositorio
import pt.ipvc.juventudeexplore.data.model.Posicao
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.model.Roteiro
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio

// O que o ecra Mapa mostra
data class MapaUiState(
    // true enquanto as pousadas estao a vir do Firestore
    val aCarregar: Boolean = true,
    // mensagem de erro (null = sem erro)
    val erro: String? = null,
    // texto escrito na pesquisa do mapa
    val pesquisa: String = "",
    // pousadas que aparecem no mapa
    val pousadas: List<Pousada> = emptyList(),
    // roteiros (para os pontos de patrimonio)
    val roteiros: List<Roteiro> = emptyList(),
    // CP4: onde o telemovel esta (null = sem localizacao)
    val posicao: Posicao? = null
)

// ViewModel do ecra Mapa
// CP4: AndroidViewModel, porque a localizacao precisa do contexto da app
class MapaViewModel(aplicacao: Application) : AndroidViewModel(aplicacao) {

    private val repositorio = JuventudeRepositorio.instancia
    private val localizacao = LocalizacaoRepositorio(aplicacao)

    // A tarefa que esta a receber as posicoes (null = GPS desligado)
    private var tarefaLocalizacao: Job? = null

    private val _uiState = MutableStateFlow(MapaUiState())
    val uiState: StateFlow<MapaUiState> = _uiState.asStateFlow()

    init {
        carregar()
    }

    fun carregar() {
        _uiState.update { it.copy(aCarregar = true, erro = null) }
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

    // CP4: true se ainda for preciso pedir a permissao ao utilizador
    fun precisaPermissao(): Boolean = !localizacao.temPermissao()

    // CP4: comeca a receber a posicao (chamado quando o ecra abre e depois de dar permissao)
    fun ligarLocalizacao() {
        if (!localizacao.temPermissao() || tarefaLocalizacao != null) return
        tarefaLocalizacao = viewModelScope.launch {
            localizacao.posicoes().collect { posicao ->
                _uiState.update { it.copy(posicao = posicao) }
            }
        }
    }

    // CP4: deixa de receber a posicao (chamado quando se sai do ecra)
    fun desligarLocalizacao() {
        tarefaLocalizacao?.cancel()
        tarefaLocalizacao = null
    }

    // Pousadas cuja cidade ou nome contem a pesquisa
    private fun atualizarLista() {
        val texto = _uiState.value.pesquisa.trim()
        val pousadas = repositorio.pousadas().filter {
            texto.isBlank() ||
                it.cidade.contains(texto, ignoreCase = true) ||
                it.nome.contains(texto, ignoreCase = true)
        }
        _uiState.update { it.copy(pousadas = pousadas, roteiros = repositorio.roteiros()) }
    }
}
