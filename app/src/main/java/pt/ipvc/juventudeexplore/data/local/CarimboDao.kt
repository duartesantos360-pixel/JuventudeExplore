package pt.ipvc.juventudeexplore.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Extra (passaporte): as consultas a tabela "carimbos"
@Dao
interface CarimboDao {

    // Todos os carimbos ganhos (Flow: o passaporte atualiza-se sozinho)
    @Query("SELECT * FROM carimbos ORDER BY ganhoEm DESC")
    fun todos(): Flow<List<CarimboEntidade>>

    // IGNORE: se o ponto ja estiver carimbado, nao faz nada e devolve -1
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun carimbar(carimbo: CarimboEntidade): Long
}
