package pt.ipvc.juventudeexplore

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import pt.ipvc.juventudeexplore.data.sincronizacao.SincronizacaoWorker

// Final: a classe Application corre uma vez, quando a app arranca (antes de qualquer ecra).
// Esta registada no AndroidManifest (android:name=".JuventudeExploreAplicacao").
class JuventudeExploreAplicacao : Application() {

    override fun onCreate() {
        super.onCreate()
        // Sempre que ha uma sessao iniciada (ao abrir a app ou ao entrar na conta),
        // pede uma sincronizacao: envia o que esta pendente e traz o que esta na conta.
        FirebaseAuth.getInstance().addAuthStateListener { auth ->
            if (auth.currentUser != null) SincronizacaoWorker.agendar(this)
        }
    }
}
