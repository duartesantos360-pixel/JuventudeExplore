package pt.ipvc.juventudeexplore.data.dispositivo

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// CP4: bussola feita com dois sensores do telemovel:
//  - acelerometro: diz para onde e "baixo" (a gravidade)
//  - magnetometro: diz para onde e o norte magnetico
// Juntando os dois, o Android calcula para onde o telemovel esta virado.
class BussolaRepositorio(context: Context) {

    private val sensores = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val acelerometro: Sensor? = sensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometro: Sensor? = sensores.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    // false se o telemovel nao tiver um dos dois sensores
    fun existe(): Boolean = acelerometro != null && magnetometro != null

    // Para onde o topo do telemovel aponta, em graus: 0 = norte, 90 = este, 180 = sul, 270 = oeste
    fun direcoes(): Flow<Float> = callbackFlow {
        if (!existe()) {
            close()
            return@callbackFlow
        }
        val gravidade = FloatArray(3)
        val campo = FloatArray(3)
        var temGravidade = false
        var temCampo = false
        val rotacao = FloatArray(9)
        val orientacao = FloatArray(3)

        val ouvinte = object : SensorEventListener {
            override fun onSensorChanged(evento: SensorEvent) {
                // Filtro simples: mistura o valor novo com o antigo para a seta nao tremer
                val destino = if (evento.sensor.type == Sensor.TYPE_ACCELEROMETER) gravidade else campo
                for (i in 0..2) destino[i] = 0.85f * destino[i] + 0.15f * evento.values[i]
                if (evento.sensor.type == Sensor.TYPE_ACCELEROMETER) temGravidade = true else temCampo = true

                if (temGravidade && temCampo && SensorManager.getRotationMatrix(rotacao, null, gravidade, campo)) {
                    SensorManager.getOrientation(rotacao, orientacao)
                    // orientacao[0] = azimute em radianos (-pi a pi); passa para 0..360 graus
                    val graus = (Math.toDegrees(orientacao[0].toDouble()).toFloat() + 360f) % 360f
                    trySend(graus)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, precisao: Int) {}
        }
        sensores.registerListener(ouvinte, acelerometro, SensorManager.SENSOR_DELAY_UI)
        sensores.registerListener(ouvinte, magnetometro, SensorManager.SENSOR_DELAY_UI)
        // Quando o ecra deixa de ouvir, desliga os sensores (poupa bateria)
        awaitClose { sensores.unregisterListener(ouvinte) }
    }
}
