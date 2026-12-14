package pt.ipvc.juventudeexplore.ui.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.R
import pt.ipvc.juventudeexplore.data.dispositivo.LocalizacaoRepositorio
import pt.ipvc.juventudeexplore.data.model.Posicao
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio
import pt.ipvc.juventudeexplore.util.distanciaKm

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
    val pousadas: List<Pousada> = emptyList(),
    // CP4: onde o telemovel esta (null = sem localizacao)
    val posicao: Posicao? = null,
    // CP4: distancia (km) de cada pousada ate ao telemovel, pelo numero da pousada
    val distancias: Map<Int, Double> = emptyMap()
)

// ViewModel do ecra Explorar
// CP4: AndroidViewModel, porque a localizacao precisa do contexto da app
class ExplorarViewModel(aplicacao: Application) : AndroidViewModel(aplicacao) {

    // A mesma instancia do repositorio para a app toda (feito pelo Mota)
    private val repositorio = JuventudeRepositorio.instancia
    private val localizacao = LocalizacaoRepositorio(aplicacao)
    private var tarefaLocalizacao: Job? = null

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

    // CP4: true se ainda for preciso pedir a permissao ao utilizador
    fun precisaPermissao(): Boolean = !localizacao.temPermissao()

    // CP4: comeca a receber a posicao; a cada posicao nova recalcula as distancias
    fun ligarLocalizacao() {
        if (!localizacao.temPermissao() || tarefaLocalizacao != null) return
        tarefaLocalizacao = viewModelScope.launch {
            localizacao.posicoes().collect { posicao ->
                _uiState.update { it.copy(posicao = posicao) }
                atualizarLista()
            }
        }
    }

    fun desligarLocalizacao() {
        tarefaLocalizacao?.cancel()
        tarefaLocalizacao = null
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
        // CP4: com localizacao, calcula a distancia a cada pousada
        val posicao = estado.posicao
        val distancias: Map<Int, Double> = if (posicao == null) emptyMap() else
            encontradas.associate { it.id to distanciaKm(posicao.latitude, posicao.longitude, it.latitude, it.longitude) }
        val pousadas = when (estado.filtro) {
            // Com localizacao, "Todas" fica da mais perto para a mais longe
            Filtro.TODAS -> if (posicao == null) encontradas else encontradas.sortedBy { distancias[it.id] }
            Filtro.MAIS_BARATAS -> encontradas.sortedBy { it.precos.desde }
            Filtro.ACESSIVEIS -> encontradas.filter { it.acessivel }
        }
        _uiState.update { it.copy(pousadas = pousadas, distancias = distancias) }
    }
}
