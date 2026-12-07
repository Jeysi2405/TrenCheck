package com.trencheck.app.domain.geofence

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingEvent
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.trencheck.app.TrenCheckApplication
import com.trencheck.app.data.local.StationEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StopAlertState(
    val isActive: Boolean = false,
    val originStation: StationEntity? = null,
    val destinationStation: StationEntity? = null,
    val triggerStation: StationEntity? = null,
    val distanceToTriggerMeters: Int? = null,
    val alertTriggered: Boolean = false,
    val statusMessage: String = "",
)

interface StopAlertController {
    val state: StateFlow<StopAlertState>

    fun hasLocationPermission(): Boolean

    fun isLocationProviderEnabled(): Boolean = true

    fun startAlert(
        origin: StationEntity,
        destination: StationEntity,
        triggerStation: StationEntity,
    ): Boolean

    fun cancelAlert()
}

/**
 * Combines Android GeofencingClient + FusedLocationProviderClient to monitor proximity to the
 * station 1 stop ahead of the commuter's destination and trigger a quiet vibration-only alert.
 */
class StopAlertManager(
    private val context: Context,
) : StopAlertController {

    private val appContext = context.applicationContext
    private val geofencingClient: GeofencingClient =
        LocationServices.getGeofencingClient(appContext)
    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    private val _state = MutableStateFlow(StopAlertState())
    override val state: StateFlow<StopAlertState> = _state.asStateFlow()

    private var activeLocationCallback: LocationCallback? = null

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(appContext, StopAlertGeofenceReceiver::class.java).apply {
            action = ACTION_GEOFENCE_EVENT
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        PendingIntent.getBroadcast(appContext, GEOFENCE_REQUEST_CODE, intent, flags)
    }

    override fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    override fun isLocationProviderEnabled(): Boolean {
        return runCatching {
            val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                manager.isLocationEnabled
            } else {
                @Suppress("DEPRECATION")
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    override fun startAlert(
        origin: StationEntity,
        destination: StationEntity,
        triggerStation: StationEntity,
    ): Boolean {
        if (!hasLocationPermission() || !isLocationProviderEnabled()) {
            return false
        }

        // Clear any prior geofence / location listener
        stopTrackingInternal()

        val status = if (triggerStation.id == destination.id) {
            "Alert armed for ${destination.name} (1 stop away)."
        } else {
            "Alert armed: vibrates at ${triggerStation.name} (1 stop before ${destination.name})."
        }

        return try {
            // 1. Register Geofence on the alert station (1 stop before destination)
            val geofence = Geofence.Builder()
                .setRequestId(GEOFENCE_ID)
                .setCircularRegion(
                    triggerStation.latitude,
                    triggerStation.longitude,
                    TRIGGER_RADIUS_METERS,
                )
                .setExpirationDuration(GEOFENCE_EXPIRATION_MS)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .build()

            val geofencingRequest = GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofence(geofence)
                .build()

            geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent)

            // 2. Start Fused Location proximity monitoring for live distance & foreground backup trigger
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                LOCATION_INTERVAL_MS,
            )
                .setMinUpdateIntervalMillis(LOCATION_FASTEST_INTERVAL_MS)
                .build()

            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc = result.lastLocation ?: return
                    onLocationUpdated(loc)
                }
            }
            activeLocationCallback = callback
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                callback,
                Looper.getMainLooper(),
            )

            _state.value = StopAlertState(
                isActive = true,
                originStation = origin,
                destinationStation = destination,
                triggerStation = triggerStation,
                distanceToTriggerMeters = null,
                alertTriggered = false,
                statusMessage = status,
            )
            true
        } catch (_: SecurityException) {
            stopTrackingInternal()
            _state.value = StopAlertState()
            false
        } catch (_: Exception) {
            stopTrackingInternal()
            _state.value = StopAlertState()
            false
        }
    }

    override fun cancelAlert() {
        stopTrackingInternal()
        _state.value = StopAlertState()
    }

    internal fun onGeofenceEntered() {
        val current = _state.value
        if (!current.isActive || current.alertTriggered) return
        fireVibrationAlert(current)
    }

    private fun onLocationUpdated(location: Location) {
        val current = _state.value
        val target = current.triggerStation ?: return
        if (!current.isActive) return

        val results = FloatArray(1)
        Location.distanceBetween(
            location.latitude,
            location.longitude,
            target.latitude,
            target.longitude,
            results,
        )
        val distanceMeters = results[0].toInt()

        if (!current.alertTriggered && distanceMeters <= TRIGGER_RADIUS_METERS) {
            fireVibrationAlert(current.copy(distanceToTriggerMeters = distanceMeters))
        } else {
            _state.update { it.copy(distanceToTriggerMeters = distanceMeters) }
        }
    }

    private fun fireVibrationAlert(current: StopAlertState) {
        triggerQuietVibration()
        val destName = current.destinationStation?.name ?: "destination"
        val triggerName = current.triggerStation?.name ?: "previous station"
        _state.value = current.copy(
            alertTriggered = true,
            statusMessage = "Approaching $triggerName. Prepare to exit at $destName.",
        )
        stopTrackingInternal()
    }

    private fun stopTrackingInternal() {
        activeLocationCallback?.let { cb ->
            runCatching { fusedLocationClient.removeLocationUpdates(cb) }
        }
        activeLocationCallback = null
        runCatching { geofencingClient.removeGeofences(geofencePendingIntent) }
    }

    private fun triggerQuietVibration() {
        // Distinct 3-pulse vibration-only pattern (quiet, no sound)
        val timings = longArrayOf(0, 350, 180, 350, 180, 500)
        val amplitudes = intArrayOf(0, 220, 0, 220, 0, 255)

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(timings, amplitudes, -1),
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            }
        }
    }

    companion object {
        const val ACTION_GEOFENCE_EVENT = "com.trencheck.app.ACTION_STOP_ALERT_GEOFENCE"
        private const val GEOFENCE_ID = "trencheck_stop_alert_geofence"
        private const val GEOFENCE_REQUEST_CODE = 1042
        private const val TRIGGER_RADIUS_METERS = 350f
        private const val GEOFENCE_EXPIRATION_MS = 2 * 60 * 60 * 1000L // 2 hours
        private const val LOCATION_INTERVAL_MS = 10_000L
        private const val LOCATION_FASTEST_INTERVAL_MS = 5_000L
    }
}

class StopAlertGeofenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != StopAlertManager.ACTION_GEOFENCE_EVENT) return
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return
        if (event.geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            val app = context.applicationContext as? TrenCheckApplication ?: return
            app.container.stopAlertManager.onGeofenceEntered()
        }
    }
}
