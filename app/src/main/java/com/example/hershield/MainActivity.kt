package com.example.hershieldapp

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var btnSos: Button
    private lateinit var tvStatus: TextView

    private val LOCATION_PERMISSION_REQUEST = 100
    private val SMS_PERMISSION_REQUEST = 101

    // TODO: put your real emergency numbers here
    private val emergencyNumbers = listOf(
        "9999999999", // e.g. Parent
        "8888888888"  // e.g. Friend
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        btnSos = findViewById(R.id.btnSos)
        tvStatus = findViewById(R.id.tvStatus)

        btnSos.setOnClickListener {
            checkPermissionsAndSendSos()
        }
    }

    private fun checkPermissionsAndSendSos() {
        val locationGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val smsGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

        val neededPermissions = mutableListOf<String>()
        if (!locationGranted) {
            neededPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (!smsGranted) {
            neededPermissions.add(Manifest.permission.SEND_SMS)
        }

        if (neededPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                neededPermissions.toTypedArray(),
                LOCATION_PERMISSION_REQUEST
            )
        } else {
            // permissions already granted
            sendSosWithLocation()
        }
    }

    private fun sendSosWithLocation() {
        tvStatus.text = "Getting your location..."
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "Location permission not granted", Toast.LENGTH_SHORT).show()
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    val lat = location.latitude
                    val lon = location.longitude
                    val mapsLink = "http://maps.google.com/maps?q=$lat,$lon"

                    val message =
                        "I need help. This is my location: $mapsLink"

                    tvStatus.text = "Location found. Sending SOS SMS..."

                    try {
                        val smsManager = SmsManager.getDefault()
                        for (number in emergencyNumbers) {
                            smsManager.sendTextMessage(
                                number,
                                null,
                                message,
                                null,
                                null
                            )
                        }
                        Toast.makeText(this, "SOS sent to emergency contacts", Toast.LENGTH_LONG)
                            .show()
                        tvStatus.text = "SOS sent successfully."
                    } catch (e: Exception) {
                        Toast.makeText(this, "Failed to send SMS: ${e.message}", Toast.LENGTH_LONG)
                            .show()
                        tvStatus.text = "Error sending SOS."
                    }
                } else {
                    tvStatus.text = "Unable to get location."
                    Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                tvStatus.text = "Failed to get location."
                Toast.makeText(this, "Failed to get location", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                sendSosWithLocation()
            } else {
                Toast.makeText(this, "Permissions denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}