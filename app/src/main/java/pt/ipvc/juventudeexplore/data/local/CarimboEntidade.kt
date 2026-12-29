package pt.ipvc.juventudeexplore.data.local

import androidx.room.Entity

// Extra (passaporte): um carimbo ganho num ponto de um roteiro a pe.
// A chave e o par (roteiro, ponto): o mesmo ponto so se carimba uma vez.
@Entity(tableName = "carimbos", primaryKeys = ["roteiroId", "ponto"])
data class CarimboEntidade(
    val roteiroId: Int,
    // posicao do ponto no roteiro (0 = primeira paragem)
    val ponto: Int,
    // quando foi ganho
    val ganhoEm: Long = System.currentTimeMillis()
)
