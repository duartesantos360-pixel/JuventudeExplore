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
import pt.ipvc.juventudeexplore.data.local.ReservaEntidade
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.model.TipoQuarto
import pt.ipvc.juventudeexplore.data.model.precoNoite
import pt.ipvc.juventudeexplore.data.repository.JuventudeRepositorio
import pt.ipvc.juventudeexplore.data.repository.ReservasRepositorio
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Por agora as reservas sao sempre de 2 noites, a comecar daqui a uma semana
private const val NOITES = 2

// O que o ecra Reservar mostra
data class ReservaUiState(
    val pousada: Pousada? = null,
    val entrada: String = "",
    val saida: String = "",
    val tipo: TipoQuarto = TipoQuarto.DORMITORIO,
    val nome: String = "",
    val email: String = "",
    // mensagem se faltar alguma coisa (null = sem erro)
    val erro: String? = null,
    // true enquanto grava no Room
    val aGravar: Boolean = false,
    // a reserva depois de gravada (null = ainda nao confirmou)
    val confirmada: ReservaEntidade? = null
)

// CP4: ViewModel do ecra Reservar. Ao confirmar, grava a reserva no Room.
class ReservaViewModel(
    aplicacao: Application,
    estadoGuardado: SavedStateHandle
) : AndroidViewModel(aplicacao) {

    private val repositorio = JuventudeRepositorio.instancia
    private val reservas = ReservasRepositorio.obter(aplicacao)
    private val pousadaId: Int = estadoGuardado["id"] ?: 0

    private val _uiState = MutableStateFlow(ReservaUiState())
    val uiState: StateFlow<ReservaUiState> = _uiState.asStateFlow()

    init {
        val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val entrada = LocalDate.now().plusDays(7)
        _uiState.update {
            it.copy(
                pousada = repositorio.pousada(pousadaId),
                entrada = entrada.format(formato),
                saida = entrada.plusDays(NOITES.toLong()).format(formato)
            )
        }
        // Garante as pousadas do Firestore (o pedido e feito no repositorio)
        viewModelScope.launch {
            repositorio.carregarPousadas()
            _uiState.update { it.copy(pousada = repositorio.pousada(pousadaId)) }
        }
    }

    fun mudarTipo(tipo: TipoQuarto) = _uiState.update { it.copy(tipo = tipo) }
    fun mudarNome(nome: String) = _uiState.update { it.copy(nome = nome, erro = null) }
    fun mudarEmail(email: String) = _uiState.update { it.copy(email = email, erro = null) }

    // Confirma: verifica os dados e grava a reserva no Room
    fun confirmar() {
        val estado = _uiState.value
        val pousada = estado.pousada ?: return
        val preco = pousada.precoNoite(estado.tipo) ?: return
        when {
            estado.nome.isBlank() -> {
                _uiState.update { it.copy(erro = "Escreve o teu nome.") }
                return
            }
            !estado.email.contains("@") -> {
                _uiState.update { it.copy(erro = "Escreve um email válido.") }
                return
            }
        }
        if (estado.aGravar) return
        _uiState.update { it.copy(aGravar = true) }
        viewModelScope.launch {
            val reserva = reservas.reservar(
                ReservaEntidade(
                    pousadaId = pousada.id,
                    tipoQuarto = estado.tipo.name,
                    nome = estado.nome.trim(),
                    email = estado.email.trim(),
                    entrada = estado.entrada,
                    saida = estado.saida,
                    noites = NOITES,
                    total = preco * NOITES
                )
            )
            _uiState.update { it.copy(aGravar = false, confirmada = reserva) }
        }
    }
}
