package pt.ipvc.juventudeexplore.data.sincronizacao

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import pt.ipvc.juventudeexplore.data.repository.SincronizacaoRepositorio
import java.util.concurrent.TimeUnit

// Final: trabalho do WorkManager que sincroniza o Room com o Firestore.
// O WorkManager garante que corre, mesmo que a app seja fechada,
// e so quando houver internet (restricao CONNECTED).
class SincronizacaoWorker(
    context: Context,
    parametros: WorkerParameters
) : CoroutineWorker(context, parametros) {

    override suspend fun doWork(): Result {
        val correuBem = SincronizacaoRepositorio.obter(applicationContext).sincronizar()
        // retry: o WorkManager volta a tentar mais tarde (cada vez espera mais)
        return if (correuBem) Result.success() else Result.retry()
    }

    companion object {
        private const val NOME = "sincronizacao"

        // Pede uma sincronizacao. Chamado sempre que se muda um favorito ou uma reserva,
        // e quando alguem entra na conta.
        fun agendar(context: Context) {
            val pedido = OneTimeWorkRequestBuilder<SincronizacaoWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)   // so com internet
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()
            // Trabalho unico: se ja houver um, este fica na fila a seguir (nao corre dois ao mesmo tempo)
            WorkManager.getInstance(context)
                .enqueueUniqueWork(NOME, ExistingWorkPolicy.APPEND_OR_REPLACE, pedido)
        }
    }
}
