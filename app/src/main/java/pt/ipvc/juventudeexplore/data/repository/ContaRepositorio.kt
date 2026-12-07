package pt.ipvc.juventudeexplore.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

// Fala com o Firebase Authentication (login com email e palavra-passe).
class ContaRepositorio(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    // Email de quem tem sessao iniciada, ou null se ninguem entrou
    fun emailAtual(): String? = auth.currentUser?.email

    // Nome de quem tem sessao iniciada (guardado ao criar a conta)
    fun nomeAtual(): String? = auth.currentUser?.displayName

    // Entrar numa conta que ja existe. Lanca uma excecao se falhar.
    suspend fun entrar(email: String, palavraPasse: String) {
        auth.signInWithEmailAndPassword(email, palavraPasse).await()
    }

    // Criar uma conta nova e guardar o nome no perfil do utilizador
    suspend fun criarConta(nome: String, email: String, palavraPasse: String) {
        val resultado = auth.createUserWithEmailAndPassword(email, palavraPasse).await()
        val perfil = UserProfileChangeRequest.Builder().setDisplayName(nome).build()
        resultado.user?.updateProfile(perfil)?.await()
    }

    // Terminar a sessao
    fun sair() {
        auth.signOut()
    }
}
