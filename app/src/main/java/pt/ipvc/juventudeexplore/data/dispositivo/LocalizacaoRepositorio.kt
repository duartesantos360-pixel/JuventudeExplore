package pt.ipvc.juventudeexplore.data.dispositivo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import pt.ipvc.juventudeexplore.data.model.Posicao

// CP4: fala com o servico de localizacao do Android (Fused Location Provider).
// So este ficheiro sabe usar o GPS; os ViewModels so recebem as posicoes.
class LocalizacaoRepositorio(context: Context) {

    private val contexto = context.applicationContext
    private val cliente = LocationServices.getFusedLocationProviderClient(contexto)

    // true se o utilizador ja deu permissao (precisa ou da precisa ou da aproximada)
    fun temPermissao(): Boolean =
        ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    // Posicoes do telemovel, de 5 em 5 segundos, enquanto alguem estiver a ouvir.
    // callbackFlow: transforma o "callback" do Android num Flow do Kotlin.
    @SuppressLint("MissingPermission")  // a permissao e verificada logo a seguir
    fun posicoes(): Flow<Posicao> = callbackFlow {
        if (!temPermissao()) {
            close()                       // sem permissao: o Flow acaba sem posicoes
            return@callbackFlow
        }
        val pedido = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000L).build()
        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                resultado.lastLocation?.let { trySend(Posicao(it.latitude, it.longitude)) }
            }
        }
        cliente.requestLocationUpdates(pedido, callback, Looper.getMainLooper())
        // Quando o ecra deixa de ouvir, desliga o GPS (poupa bateria)
        awaitClose { cliente.removeLocationUpdates(callback) }
    }
}
