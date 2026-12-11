package pt.ipvc.juventudeexplore.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

// Fala com o Firebase Authentication (login com email e palavra-passe).
// Os pedidos a API e o tratamento dos erros ficam todos aqui: cada funcao
// devolve null se correu bem, ou a mensagem de erro para o ecra mostrar.
class ContaRepositorio(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    // Email de quem tem sessao iniciada, ou null se ninguem entrou
    fun emailAtual(): String? = auth.currentUser?.email

    // Nome de quem tem sessao iniciada (guardado ao criar a conta)
    fun nomeAtual(): String? = auth.currentUser?.displayName

    // Entrar numa conta que ja existe
    suspend fun entrar(email: String, palavraPasse: String): String? = try {
        auth.signInWithEmailAndPassword(email, palavraPasse).await()
        null
    } catch (e: Exception) {
        mensagemDeErro(e)
    }

    // Criar uma conta nova e guardar o nome no perfil do utilizador
    suspend fun criarConta(nome: String, email: String, palavraPasse: String): String? = try {
        val resultado = auth.createUserWithEmailAndPassword(email, palavraPasse).await()
        val perfil = UserProfileChangeRequest.Builder().setDisplayName(nome).build()
        resultado.user?.updateProfile(perfil)?.await()
        null
    } catch (e: Exception) {
        mensagemDeErro(e)
    }

    // Terminar a sessao
    fun sair() {
        auth.signOut()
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
