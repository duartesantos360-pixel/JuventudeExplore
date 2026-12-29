package pt.ipvc.juventudeexplore.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// As perguntas (SQL) que se podem fazer a tabela "reservas"
@Dao
interface ReservaDao {

    // Todas as reservas, as mais recentes primeiro (Flow: atualiza-se sozinho)
    @Query("SELECT * FROM reservas WHERE apagado = 0 ORDER BY criadaEm DESC")
    fun todas(): Flow<List<ReservaEntidade>>

    // Grava uma reserva nova e devolve o numero (id) que o Room lhe deu
    @Insert
    suspend fun inserir(reserva: ReservaEntidade): Long

    // Cancelar. Final: nao apaga logo; marca como apagada e por sincronizar
    @Query("UPDATE reservas SET apagado = 1, sincronizado = 0 WHERE id = :id")
    suspend fun cancelar(id: Long)

    // ---------- Final: usadas pela sincronizacao ----------

    // O que ainda nao foi enviado para o Firestore (novas e canceladas)
    @Query("SELECT * FROM reservas WHERE sincronizado = 0")
    suspend fun pendentes(): List<ReservaEntidade>

    @Query("UPDATE reservas SET sincronizado = 1 WHERE id = :id")
    suspend fun marcarSincronizada(id: Long)

    // Depois de apagar na nuvem, apaga de vez no telemovel
    @Query("DELETE FROM reservas WHERE id = :id")
    suspend fun apagarDeVez(id: Long)

    // true se a reserva (feita neste momento) ja estiver no telemovel
    @Query("SELECT EXISTS(SELECT 1 FROM reservas WHERE criadaEm = :criadaEm)")
    suspend fun existeCriadaEm(criadaEm: Long): Boolean
}
