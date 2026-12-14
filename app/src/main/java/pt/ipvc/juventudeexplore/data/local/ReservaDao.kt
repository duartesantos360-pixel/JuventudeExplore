package pt.ipvc.juventudeexplore.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// As perguntas (SQL) que se podem fazer a tabela "reservas"
@Dao
interface ReservaDao {

    // Todas as reservas, as mais recentes primeiro (Flow: atualiza-se sozinho)
    @Query("SELECT * FROM reservas ORDER BY criadaEm DESC")
    fun todas(): Flow<List<ReservaEntidade>>

    // Grava uma reserva nova e devolve o numero (id) que o Room lhe deu
    @Insert
    suspend fun inserir(reserva: ReservaEntidade): Long

    // Apaga uma reserva (cancelar)
    @Query("DELETE FROM reservas WHERE id = :id")
    suspend fun cancelar(id: Long)
}
