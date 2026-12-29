package pt.ipvc.juventudeexplore.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

// Uma linha da tabela "reservas": tudo o que se escolheu no ecra Reservar
@Entity(tableName = "reservas")
data class ReservaEntidade(
    // numero da reserva; autoGenerate: o Room da 1, 2, 3... sozinho
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pousadaId: Int,
    // nome do TipoQuarto (DORMITORIO, DUPLO ou PRIVADO)
    val tipoQuarto: String,
    val nome: String,
    val email: String,
    // datas ja escritas como aparecem no ecra (ex.: "18/12/2026")
    val entrada: String,
    val saida: String,
    val noites: Int,
    val total: Double,
    // quando foi feita (para mostrar as mais recentes primeiro)
    val criadaEm: Long = System.currentTimeMillis(),
    // Final (sincronizacao): false = ainda nao foi enviada para o Firestore
    val sincronizado: Boolean = false,
    // Final (sincronizacao): true = foi cancelada, mas o Firestore ainda nao sabe
    val apagado: Boolean = false
)

// Codigo que aparece ao utilizador, feito a partir do numero: 7 -> "JE-0007"
val ReservaEntidade.codigo: String
    get() = String.format(Locale.ROOT, "JE-%04d", id)

// Final: nome do documento no Firestore. O id do Room pode repetir-se noutro telemovel,
// por isso usa-se o momento em que a reserva foi feita.
val ReservaEntidade.idNuvem: String
    get() = criadaEm.toString()
