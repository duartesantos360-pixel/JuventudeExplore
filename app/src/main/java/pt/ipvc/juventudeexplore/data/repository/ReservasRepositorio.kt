package pt.ipvc.juventudeexplore.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import pt.ipvc.juventudeexplore.data.local.BaseDados
import pt.ipvc.juventudeexplore.data.local.ReservaDao
import pt.ipvc.juventudeexplore.data.local.ReservaEntidade

// Unica porta de entrada para as reservas guardadas no telemovel (Room)
class ReservasRepositorio(private val dao: ReservaDao) {

    // Todas as reservas (atualiza-se sozinho quando a tabela muda)
    fun reservas(): Flow<List<ReservaEntidade>> = dao.todas()

    // Grava a reserva e devolve-a com o numero (id) que o Room lhe deu
    suspend fun reservar(reserva: ReservaEntidade): ReservaEntidade {
        val id = dao.inserir(reserva)
        return reserva.copy(id = id)
    }

    // Cancela (apaga) uma reserva
    suspend fun cancelar(id: Long) = dao.cancelar(id)

    companion object {
        fun obter(context: Context) = ReservasRepositorio(BaseDados.obter(context).reservaDao())
    }
}
