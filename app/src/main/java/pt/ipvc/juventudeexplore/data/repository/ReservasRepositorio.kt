package pt.ipvc.juventudeexplore.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import pt.ipvc.juventudeexplore.data.local.BaseDados
import pt.ipvc.juventudeexplore.data.local.ReservaDao
import pt.ipvc.juventudeexplore.data.local.ReservaEntidade
import pt.ipvc.juventudeexplore.data.sincronizacao.SincronizacaoWorker

// Unica porta de entrada para as reservas guardadas no telemovel (Room)
// Final: aoMudar e chamado depois de cada mudanca, para pedir uma sincronizacao.
class ReservasRepositorio(
    private val dao: ReservaDao,
    private val aoMudar: () -> Unit = {}
) {

    // Todas as reservas (atualiza-se sozinho quando a tabela muda)
    fun reservas(): Flow<List<ReservaEntidade>> = dao.todas()

    // Grava a reserva e devolve-a com o numero (id) que o Room lhe deu
    suspend fun reservar(reserva: ReservaEntidade): ReservaEntidade {
        val id = dao.inserir(reserva)
        aoMudar()
        return reserva.copy(id = id)
    }

    // Cancela uma reserva (fica marcada ate a sincronizacao a apagar na nuvem)
    suspend fun cancelar(id: Long) {
        dao.cancelar(id)
        aoMudar()
    }

    companion object {
        fun obter(context: Context): ReservasRepositorio {
            val app = context.applicationContext
            return ReservasRepositorio(BaseDados.obter(app).reservaDao()) {
                SincronizacaoWorker.agendar(app)
            }
        }
    }
}
