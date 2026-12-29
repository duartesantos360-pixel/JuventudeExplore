package pt.ipvc.juventudeexplore.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Uma linha da tabela "favoritos": guarda so o numero da pousada.
// Os dados da pousada (nome, preco...) continuam a vir do repositorio.
@Entity(tableName = "favoritos")
data class FavoritoEntidade(
    // numero da pousada; e a chave, por isso a mesma pousada nao fica repetida
    @PrimaryKey val pousadaId: Int,
    // quando foi marcada (para mostrar as mais recentes primeiro)
    val adicionadoEm: Long = System.currentTimeMillis(),
    // Final (sincronizacao): false = ainda nao foi enviado para o Firestore
    val sincronizado: Boolean = false,
    // Final (sincronizacao): true = foi desmarcado, mas o Firestore ainda nao sabe.
    // Fica na tabela ate a sincronizacao o apagar tambem na nuvem.
    val apagado: Boolean = false
)
