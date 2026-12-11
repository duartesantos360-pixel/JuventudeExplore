package pt.ipvc.juventudeexplore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipvc.juventudeexplore.data.repository.ContaRepositorio

// O que o ecra "Entrar / criar conta" mostra
data class ContaUiState(
    // email de quem tem sessao iniciada (null = ninguem)
    val emailSessao: String? = null,
    // nome de quem tem sessao iniciada
    val nomeSessao: String? = null,
    // true enquanto espera pela resposta
    val aCarregar: Boolean = false,
    // mensagem de erro para mostrar (null = sem erro)
    val erro: String? = null
)

// Estado do ecra de login. Nao fala com o Firebase: pede tudo ao ContaRepositorio.
class ContaViewModel : ViewModel() {

    private val repositorio = ContaRepositorio()

    // Ao abrir, ve se ja ha alguem com sessao iniciada (o Firebase lembra-se)
    private val _uiState = MutableStateFlow(
        ContaUiState(emailSessao = repositorio.emailAtual(), nomeSessao = repositorio.nomeAtual())
    )
    val uiState: StateFlow<ContaUiState> = _uiState.asStateFlow()

    fun entrar(email: String, palavraPasse: String) {
        if (email.isBlank() || palavraPasse.isBlank()) {
            _uiState.update { it.copy(erro = "Preenche o email e a palavra-passe.") }
            return
        }
        executar { repositorio.entrar(email.trim(), palavraPasse) }
    }

    fun criarConta(nome: String, email: String, palavraPasse: String) {
        if (nome.isBlank() || email.isBlank() || palavraPasse.isBlank()) {
            _uiState.update { it.copy(erro = "Preenche o nome, o email e a palavra-passe.") }
            return
        }
        executar { repositorio.criarConta(nome.trim(), email.trim(), palavraPasse) }
    }

    fun sair() {
        repositorio.sair()
        _uiState.update { ContaUiState() }
    }

    // Espera pela resposta do repositorio numa corrotina e atualiza o estado.
    // pedido devolve null se correu bem, ou a mensagem de erro.
    private fun executar(pedido: suspend () -> String?) {
        if (_uiState.value.aCarregar) return   // evita dois pedidos ao mesmo tempo
        _uiState.update { it.copy(aCarregar = true, erro = null) }
        viewModelScope.launch {
            val erro = pedido()
            _uiState.update {
                it.copy(
                    aCarregar = false,
                    erro = erro,
                    emailSessao = repositorio.emailAtual(),
                    nomeSessao = repositorio.nomeAtual()
                )
            }
        }
    }
}
