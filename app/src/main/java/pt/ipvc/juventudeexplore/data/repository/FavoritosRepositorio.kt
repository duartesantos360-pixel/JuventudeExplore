package pt.ipvc.juventudeexplore.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import pt.ipvc.juventudeexplore.data.local.BaseDados
import pt.ipvc.juventudeexplore.data.local.FavoritoDao
import pt.ipvc.juventudeexplore.data.local.FavoritoEntidade
import pt.ipvc.juventudeexplore.data.sincronizacao.SincronizacaoWorker

// Unica porta de entrada para os favoritos guardados no telemovel (Room).
// Os ViewModels pedem aqui; nao falam diretamente com a base de dados.
// Final: aoMudar e chamado depois de cada mudanca, para pedir uma sincronizacao.
class FavoritosRepositorio(
    private val dao: FavoritoDao,
    private val aoMudar: () -> Unit = {}
) {

    // Numeros das pousadas favoritas (atualiza-se sozinho quando a tabela muda)
    fun idsFavoritos(): Flow<List<Int>> = dao.idsFavoritos()

    // Se uma pousada esta nos favoritos
    fun eFavorito(pousadaId: Int): Flow<Boolean> = dao.eFavorito(pousadaId)

    // Marca ou desmarca uma pousada
    suspend fun mudarFavorito(pousadaId: Int, favorito: Boolean) {
        // Fica marcado como "por sincronizar" ate a sincronizacao o enviar
        if (favorito) dao.adicionar(FavoritoEntidade(pousadaId))
        else dao.marcarApagado(pousadaId)
        aoMudar()
    }

    companion object {
        fun obter(context: Context): FavoritosRepositorio {
            val app = context.applicationContext
            return FavoritosRepositorio(BaseDados.obter(app).favoritoDao()) {
                SincronizacaoWorker.agendar(app)
            }
        }
    }
}
