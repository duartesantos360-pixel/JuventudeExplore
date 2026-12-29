package pt.ipvc.juventudeexplore.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// A base de dados local da app (ficheiro "juventude_explore.db" no telemovel).
// entities: as tabelas. version: sobe sempre que se muda uma tabela.
// CP4 (Mota): tabela nova "reservas", por isso a versao passou de 1 para 2
// Final (sincronizacao): colunas novas "sincronizado" e "apagado", versao 3
// Extra (passaporte): tabela nova "carimbos", versao 4
@Database(
    entities = [FavoritoEntidade::class, ReservaEntidade::class, CarimboEntidade::class],
    version = 4,
    exportSchema = false
)
abstract class BaseDados : RoomDatabase() {

    abstract fun favoritoDao(): FavoritoDao

    abstract fun reservaDao(): ReservaDao

    abstract fun carimboDao(): CarimboDao

    companion object {
        // Uma so ligacao a base de dados para a app toda
        @Volatile
        private var instancia: BaseDados? = null

        fun obter(context: Context): BaseDados =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    BaseDados::class.java,
                    "juventude_explore.db"
                )
                    // Se a versao mudar e nao houver migracao, apaga e cria as tabelas de novo
                    // (serve enquanto a app esta a ser desenvolvida)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instancia = it }
            }
    }
}
