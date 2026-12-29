package pt.ipvc.juventudeexplore.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import pt.ipvc.juventudeexplore.data.local.BaseDados
import pt.ipvc.juventudeexplore.data.local.CarimboDao
import pt.ipvc.juventudeexplore.data.local.CarimboEntidade

// Extra (passaporte): porta de entrada dos carimbos.
// Quem carimba e o geofencing (Tinoco) e o Roteiro a pe; o Passaporte so le.
class CarimbosRepositorio(private val dao: CarimboDao) {

    fun carimbos(): Flow<List<CarimboEntidade>> = dao.todos()

    // Carimba um ponto. Devolve true se for um carimbo novo
    // (false se ja estava carimbado, para nao avisar duas vezes)
    suspend fun carimbar(roteiroId: Int, ponto: Int): Boolean =
        dao.carimbar(CarimboEntidade(roteiroId, ponto)) != -1L

    companion object {
        fun obter(context: Context) = CarimbosRepositorio(BaseDados.obter(context).carimboDao())
    }
}
