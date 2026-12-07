package pt.ipvc.juventudeexplore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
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
    // true enquanto o pedido ao Firebase esta a decorrer
    val aCarregar: Boolean = false,
    // mensagem de erro para mostrar (null = sem erro)
    val erro: String? = null
)

// Estado e logica do login. O ecra so mostra e chama estas funcoes.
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

    // Faz o pedido ao Firebase numa corrotina e trata do "a carregar" e dos erros
    private fun executar(pedido: suspend () -> Unit) {
        if (_uiState.value.aCarregar) return   // evita dois pedidos ao mesmo tempo
        _uiState.update { it.copy(aCarregar = true, erro = null) }
        viewModelScope.launch {
            try {
                pedido()
                _uiState.update {
                    it.copy(
                        aCarregar = false,
                        emailSessao = repositorio.emailAtual(),
                        nomeSessao = repositorio.nomeAtual()
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(aCarregar = false, erro = mensagemDeErro(e)) }
            }
        }
    }

    // Traduz os erros do Firebase para mensagens que o utilizador percebe
    private fun mensagemDeErro(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "A palavra-passe tem de ter pelo menos 6 caracteres."
        is FirebaseAuthUserCollisionException -> "Ja existe uma conta com este email."
        is FirebaseAuthInvalidUserException -> "Nao existe nenhuma conta com este email."
        is FirebaseAuthInvalidCredentialsException -> "Email ou palavra-passe incorretos."
        is FirebaseNetworkException -> "Sem ligacao a internet. Tenta outra vez."
        else -> "Nao foi possivel concluir. Tenta outra vez."
    }
}
