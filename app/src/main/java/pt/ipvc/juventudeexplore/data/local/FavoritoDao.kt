package pt.ipvc.juventudeexplore.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO = as perguntas (SQL) que se podem fazer a tabela "favoritos".
// O Room escreve o codigo destas funcoes sozinho (com o KSP).
@Dao
interface FavoritoDao {

    // Numeros das pousadas favoritas, as mais recentes primeiro (sem as desmarcadas).
    // Flow: sempre que a tabela muda, quem esta a observar recebe a lista nova.
    @Query("SELECT pousadaId FROM favoritos WHERE apagado = 0 ORDER BY adicionadoEm DESC")
    fun idsFavoritos(): Flow<List<Int>>

    // true se a pousada estiver nos favoritos
    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE pousadaId = :pousadaId AND apagado = 0)")
    fun eFavorito(pousadaId: Int): Flow<Boolean>

    // suspend: escrever na base de dados nao pode bloquear o ecra
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun adicionar(favorito: FavoritoEntidade)

    // Final: desmarcar nao apaga logo; marca como apagado e por sincronizar
    @Query("UPDATE favoritos SET apagado = 1, sincronizado = 0 WHERE pousadaId = :pousadaId")
    suspend fun marcarApagado(pousadaId: Int)

    // ---------- Final: usadas pela sincronizacao ----------

    // O que ainda nao foi enviado para o Firestore (novos e desmarcados)
    @Query("SELECT * FROM favoritos WHERE sincronizado = 0")
    suspend fun pendentes(): List<FavoritoEntidade>

    @Query("UPDATE favoritos SET sincronizado = 1 WHERE pousadaId = :pousadaId")
    suspend fun marcarSincronizado(pousadaId: Int)

    // Depois de apagar na nuvem, apaga de vez no telemovel
    @Query("DELETE FROM favoritos WHERE pousadaId = :pousadaId")
    suspend fun apagarDeVez(pousadaId: Int)

    // true se a pousada ja estiver na tabela (mesmo desmarcada)
    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE pousadaId = :pousadaId)")
    suspend fun existe(pousadaId: Int): Boolean
}
