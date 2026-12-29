package pt.ipvc.juventudeexplore.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.data.dispositivo.BussolaRepositorio
import pt.ipvc.juventudeexplore.data.dispositivo.LocalizacaoRepositorio
import pt.ipvc.juventudeexplore.data.model.Posicao
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.model.Roteiro
import pt.ipvc.juventudeexplore.data.repository.CarimbosRepositorio
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio
import pt.ipvc.juventudeexplore.util.distanciaKm
import pt.ipvc.juventudeexplore.util.rumoGraus

// Extra (passaporte): distancia para ganhar um carimbo (30 m)
private const val DISTANCIA_CARIMBO_KM = 0.03

// O que o ecra Roteiro a pe mostra
data class RoteiroUiState(
    val roteiro: Roteiro? = null,
    val pousada: Pousada? = null,
    // paragem para onde a bussola aponta (0 = a primeira paragem do roteiro)
    val paragem: Int = 0,
    // onde o telemovel esta (null = sem localizacao: a seta parte da pousada)
    val posicao: Posicao? = null,
    // para onde o telemovel esta virado (graus; null = bussola ainda sem valor)
    val direcaoTelemovel: Float? = null,
    // angulo a rodar a seta para apontar para a paragem (null = sem bussola)
    val anguloSeta: Float? = null,
    // distancia ate a paragem, em km
    val distanciaKm: Double? = null,
    // false se o telemovel nao tiver bussola
    val temBussola: Boolean = true,
    // Extra (passaporte): mensagem quando se ganha um carimbo (null = nada a mostrar)
    val carimboGanho: String? = null
)

// CP4: ViewModel do ecra Roteiro a pe (bussola + localizacao).
class RoteiroViewModel(
    aplicacao: Application,
    estadoGuardado: SavedStateHandle
) : AndroidViewModel(aplicacao) {

    private val repositorio = JuventudeRepositorio.instancia
    private val localizacao = LocalizacaoRepositorio(aplicacao)
    private val bussola = BussolaRepositorio(aplicacao)
    private val carimbos = CarimbosRepositorio.obter(aplicacao)
    private val roteiroId: Int = estadoGuardado["id"] ?: 0

    private val _uiState = MutableStateFlow(RoteiroUiState())
    val uiState: StateFlow<RoteiroUiState> = _uiState.asStateFlow()

    private var tarefaSensores: Job? = null

    init {
        val roteiro = repositorio.roteiro(roteiroId)
        _uiState.update {
            it.copy(
                roteiro = roteiro,
                pousada = roteiro?.let { r -> repositorio.pousada(r.pousadaId) },
                temBussola = bussola.existe()
            )
        }
        recalcular()
    }

    fun precisaPermissao(): Boolean = !localizacao.temPermissao()

    // Escolher para que paragem a seta aponta (tocar numa paragem da lista)
    fun escolherParagem(indice: Int) {
        _uiState.update { it.copy(paragem = indice) }
        recalcular()
    }

    // Liga a bussola e o GPS (chamado quando o ecra abre e depois de dar permissao)
    fun ligarSensores() {
        tarefaSensores?.cancel()
        tarefaSensores = viewModelScope.launch {
            launch {
                bussola.direcoes().collect { graus ->
                    _uiState.update { it.copy(direcaoTelemovel = graus) }
                    recalcular()
                }
            }
            launch {
                localizacao.posicoes().collect { posicao ->
                    _uiState.update { it.copy(posicao = posicao) }
                    recalcular()
                    verificarCarimbos(posicao)
                }
            }
        }
    }

    // Extra (passaporte): a menos de 30 m de um ponto do roteiro, ganha-se o carimbo.
    // So mostra a mensagem se for um carimbo novo.
    private suspend fun verificarCarimbos(posicao: Posicao) {
        val roteiro = _uiState.value.roteiro ?: return
        roteiro.pontos.forEachIndexed { i, ponto ->
            val km = distanciaKm(posicao.latitude, posicao.longitude, ponto.latitude, ponto.longitude)
            if (km < DISTANCIA_CARIMBO_KM && carimbos.carimbar(roteiro.id, i)) {
                _uiState.update { it.copy(carimboGanho = "Ganhaste o carimbo: ${ponto.nome}!") }
            }
        }
    }

    // Desliga os sensores quando se sai do ecra
    fun desligarSensores() {
        tarefaSensores?.cancel()
        tarefaSensores = null
    }

    // Calcula a distancia e o angulo da seta:
    // rumo (de onde estou para a paragem) - direcao para onde o telemovel esta virado
    private fun recalcular() {
        val estado = _uiState.value
        val roteiro = estado.roteiro ?: return
        val pousada = estado.pousada ?: return
        val alvo = roteiro.pontos.getOrNull(estado.paragem) ?: return
        // Sem GPS, a seta parte da pousada (o inicio do roteiro)
        val latOrigem = estado.posicao?.latitude ?: pousada.latitude
        val lonOrigem = estado.posicao?.longitude ?: pousada.longitude

        val rumo = rumoGraus(latOrigem, lonOrigem, alvo.latitude, alvo.longitude)
        val distancia = distanciaKm(latOrigem, lonOrigem, alvo.latitude, alvo.longitude)
        val angulo = estado.direcaoTelemovel?.let { ((rumo - it + 360.0) % 360.0).toFloat() }
        _uiState.update { it.copy(anguloSeta = angulo, distanciaKm = distancia) }
    }
}
