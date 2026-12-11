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

    // Numeros das pousadas favoritas, as mais recentes primeiro.
    // Flow: sempre que a tabela muda, quem esta a observar recebe a lista nova.
    @Query("SELECT pousadaId FROM favoritos ORDER BY adicionadoEm DESC")
    fun idsFavoritos(): Flow<List<Int>>

    // true se a pousada estiver nos favoritos
    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE pousadaId = :pousadaId)")
    fun eFavorito(pousadaId: Int): Flow<Boolean>

    // suspend: escrever na base de dados nao pode bloquear o ecra
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun adicionar(favorito: FavoritoEntidade)

    @Query("DELETE FROM favoritos WHERE pousadaId = :pousadaId")
    suspend fun remover(pousadaId: Int)
}
