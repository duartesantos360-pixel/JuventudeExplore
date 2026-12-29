package pt.ipvc.juventudeexplore.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import pt.ipvc.juventudeexplore.data.local.FavoritoEntidade
import pt.ipvc.juventudeexplore.data.local.ReservaEntidade
import pt.ipvc.juventudeexplore.data.local.idNuvem

// Final: fala com o Firestore para guardar os dados de cada utilizador.
// Fica tudo em utilizadores/{uid}/favoritos e utilizadores/{uid}/reservas
// (as regras do Firestore so deixam cada pessoa ver os seus).
class SincronizacaoRemota(private val bd: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private fun favoritos(uid: String) = bd.collection("utilizadores").document(uid).collection("favoritos")
    private fun reservas(uid: String) = bd.collection("utilizadores").document(uid).collection("reservas")

    // ---------- Favoritos ----------

    suspend fun guardarFavorito(uid: String, favorito: FavoritoEntidade) {
        favoritos(uid).document(favorito.pousadaId.toString())
            .set(mapOf("pousadaId" to favorito.pousadaId, "adicionadoEm" to favorito.adicionadoEm))
            .await()
    }

    suspend fun apagarFavorito(uid: String, pousadaId: Int) {
        favoritos(uid).document(pousadaId.toString()).delete().await()
    }

    // Os favoritos que estao na conta (ja marcados como sincronizados)
    suspend fun lerFavoritos(uid: String): List<FavoritoEntidade> =
        favoritos(uid).get().await().documents.mapNotNull { documento ->
            val pousadaId = documento.getLong("pousadaId")?.toInt() ?: return@mapNotNull null
            FavoritoEntidade(
                pousadaId = pousadaId,
                adicionadoEm = documento.getLong("adicionadoEm") ?: 0L,
                sincronizado = true
            )
        }

    // ---------- Reservas ----------

    suspend fun guardarReserva(uid: String, reserva: ReservaEntidade) {
        reservas(uid).document(reserva.idNuvem).set(
            mapOf(
                "pousadaId" to reserva.pousadaId,
                "tipoQuarto" to reserva.tipoQuarto,
                "nome" to reserva.nome,
                "email" to reserva.email,
                "entrada" to reserva.entrada,
                "saida" to reserva.saida,
                "noites" to reserva.noites,
                "total" to reserva.total,
                "criadaEm" to reserva.criadaEm
            )
        ).await()
    }

    suspend fun apagarReserva(uid: String, reserva: ReservaEntidade) {
        reservas(uid).document(reserva.idNuvem).delete().await()
    }

    // As reservas que estao na conta (o id fica 0 para o Room dar um novo)
    suspend fun lerReservas(uid: String): List<ReservaEntidade> =
        reservas(uid).get().await().documents.mapNotNull { d ->
            ReservaEntidade(
                pousadaId = d.getLong("pousadaId")?.toInt() ?: return@mapNotNull null,
                tipoQuarto = d.getString("tipoQuarto") ?: return@mapNotNull null,
                nome = d.getString("nome") ?: "",
                email = d.getString("email") ?: "",
                entrada = d.getString("entrada") ?: "",
                saida = d.getString("saida") ?: "",
                noites = d.getLong("noites")?.toInt() ?: 0,
                total = d.getDouble("total") ?: 0.0,
                criadaEm = d.getLong("criadaEm") ?: return@mapNotNull null,
                sincronizado = true
            )
        }
}
