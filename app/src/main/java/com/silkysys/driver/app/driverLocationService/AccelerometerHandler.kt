import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log

class AccelerometerHandler(context: Context) : SensorEventListener {

    private val sensorManager: SensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val ALPHA = 0.8f
    private val gravity = FloatArray(3)
    private val linearAcceleration = FloatArray(3)
    private var speed = 0f
    private var lastTimestamp = 0L

    init {
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val alpha = ALPHA

        gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0]
        gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1]
        gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2]

        linearAcceleration[0] = event.values[0] - gravity[0]
        linearAcceleration[1] = event.values[1] - gravity[1]
        linearAcceleration[2] = event.values[2] - gravity[2]

        val timestamp = event.timestamp

        if (lastTimestamp != 0L) {
            val deltaTime = (timestamp - lastTimestamp) / 1_000_000_000.0f

            val accelerationMagnitude = Math.sqrt(
                (linearAcceleration[0] * linearAcceleration[0] +
                        linearAcceleration[1] * linearAcceleration[1] +
                        linearAcceleration[2] * linearAcceleration[2]).toDouble()
            ).toFloat()

            speed += accelerationMagnitude * deltaTime
        }

        lastTimestamp = timestamp
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        // Do nothing
    }

    fun getCurrentSpeedInKmh(): Float {
        return speed * 3.6f
    }
}
