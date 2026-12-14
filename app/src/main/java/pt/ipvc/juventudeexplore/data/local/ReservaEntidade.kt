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
    val criadaEm: Long = System.currentTimeMillis()
)

// Codigo que aparece ao utilizador, feito a partir do numero: 7 -> "JE-0007"
val ReservaEntidade.codigo: String
    get() = String.format(Locale.ROOT, "JE-%04d", id)
