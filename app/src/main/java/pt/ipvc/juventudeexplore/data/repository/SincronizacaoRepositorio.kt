package pt.ipvc.juventudeexplore.data.repository

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import pt.ipvc.juventudeexplore.data.local.BaseDados
import pt.ipvc.juventudeexplore.data.local.FavoritoDao
import pt.ipvc.juventudeexplore.data.local.ReservaDao
import pt.ipvc.juventudeexplore.data.remote.SincronizacaoRemota

// Final: sincroniza o Room (telemovel) com o Firestore (nuvem).
// Ideia "offline-first": a app grava sempre primeiro no Room, e funciona sem internet.
// Depois, quando ha internet e sessao iniciada:
//   1. envia o que esta por sincronizar (novos e apagados)
//   2. traz o que esta na conta e ainda nao esta no telemovel (ex.: feito noutro telemovel)
class SincronizacaoRepositorio(
    private val favoritos: FavoritoDao,
    private val reservas: ReservaDao,
    private val remoto: SincronizacaoRemota = SincronizacaoRemota(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    // true = correu bem (ou nao havia nada a fazer); false = falhou, tentar mais tarde
    suspend fun sincronizar(): Boolean {
        // Sem sessao iniciada, os dados ficam so no telemovel
        val uid = auth.currentUser?.uid ?: return true
        return try {
            enviarPendentes(uid)
            receberDaNuvem(uid)
            true
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun enviarPendentes(uid: String) {
        for (f in favoritos.pendentes()) {
            if (f.apagado) {
                remoto.apagarFavorito(uid, f.pousadaId)
                favoritos.apagarDeVez(f.pousadaId)
            } else {
                remoto.guardarFavorito(uid, f)
                favoritos.marcarSincronizado(f.pousadaId)
            }
        }
        for (r in reservas.pendentes()) {
            if (r.apagado) {
                remoto.apagarReserva(uid, r)
                reservas.apagarDeVez(r.id)
            } else {
                remoto.guardarReserva(uid, r)
                reservas.marcarSincronizada(r.id)
            }
        }
    }

    private suspend fun receberDaNuvem(uid: String) {
        for (f in remoto.lerFavoritos(uid)) {
            if (!favoritos.existe(f.pousadaId)) favoritos.adicionar(f)
        }
        for (r in remoto.lerReservas(uid)) {
            if (!reservas.existeCriadaEm(r.criadaEm)) reservas.inserir(r)
        }
    }

    companion object {
        fun obter(context: Context): SincronizacaoRepositorio {
            val bd = BaseDados.obter(context)
            return SincronizacaoRepositorio(bd.favoritoDao(), bd.reservaDao())
        }
    }
}
