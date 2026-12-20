package il.ac.afeka.examcheck

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : Activity() {
    private val gps by lazy { getSystemService(LOCATION_SERVICE) as LocationManager }
    private val campus = Location("Afeka").apply {
        latitude = 32.113510
        longitude = 34.818186
    }
    private var position: Location? = null
    private val waitingForGps = "Waiting for GPS. Set the emulator location with ExamCheck open."
    private val listener = LocationListener {
        position = it
        val message = findViewById<TextView>(R.id.message)
        if (message.text.toString() == waitingForGps) {
            message.text = "Location received. Tap Sign in again."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (checkSelfPermission(ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION), 1)
        }

        findViewById<Button>(R.id.login).setOnClickListener {
            val pin = findViewById<EditText>(R.id.pin).text.toString()
            val error = checkLogin(pin)
            findViewById<TextView>(R.id.message).text = error
            if (error == null) {
                AlertDialog.Builder(this)
                    .setTitle("Access granted")
                    .setMessage("You are signed in for the exam.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (checkSelfPermission(ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            gps.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, listener)
        }
    }

    override fun onPause() {
        gps.removeUpdates(listener)
        position = null
        super.onPause()
    }

    private fun checkLogin(pin: String): String? {
        val audio = getSystemService(AUDIO_SERVICE) as AudioManager
        val battery = (getSystemService(BATTERY_SERVICE) as BatteryManager)
            .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val today = LocalDate.now().format(DateTimeFormatter.ofPattern("ddMM"))
        val location = position

        return when {
            !gps.isProviderEnabled(LocationManager.GPS_PROVIDER) -> "Turn on location."
            checkSelfPermission(ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ->
                "Allow precise location in ExamCheck permissions."
            location == null -> waitingForGps
            location.distanceTo(campus) > 150 -> "You must be on the Afeka campus."
            Settings.Global.getInt(contentResolver, Settings.Global.AIRPLANE_MODE_ON) != 1 ->
                "Turn on airplane mode."
            audio.getStreamVolume(AudioManager.STREAM_MUSIC) != 0 -> "Mute media volume."
            battery <= 40 -> "Charge the battery above 40%."
            resources.configuration.orientation != Configuration.ORIENTATION_PORTRAIT ->
                "Switch to portrait mode."
            Settings.System.getInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION) != 0 ->
                "Turn off auto-rotate."
            pin != today + battery -> "Incorrect PIN. Use DDMM followed by the battery percentage."
            else -> null
        }
    }
}
