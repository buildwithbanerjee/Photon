package com.photon.signal

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.util.Log

class SignalService : Service() {
    companion object {
        const val ACTION_START = "com.photon.signal.START"
        const val ACTION_STOP = "com.photon.signal.STOP"
        const val EXTRA_MODE = "mode"
        const val EXTRA_STROBE_HZ = "strobe_hz"
        private const val CHANNEL_ID = "photon_signals"
        private const val NOTIFICATION_ID = 41
        private const val TAG = "PhotonSignal"
        private const val SESSION_LIMIT_MS = 3 * 60 * 1000L
    }

    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var mode = "SOS"
    private var strobeHz = 5
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        cameraManager = getSystemService(CameraManager::class.java)
        cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "PHOTON signals", NotificationManager.IMPORTANCE_LOW))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopSignal()
            ACTION_START -> {
                mode = intent.getStringExtra(EXTRA_MODE) ?: "SOS"
                strobeHz = intent.getIntExtra(EXTRA_STROBE_HZ, 5).coerceIn(2, 8)
                startForeground(NOTIFICATION_ID, buildNotification())
                startSignal()
            }
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startSignal() {
        if (cameraId == null) { stopSignal(); return }
        stopPatternOnly()
        running = true
        try {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PHOTON:Signal").apply { setReferenceCounted(false); acquire() }
            handler.postDelayed({ if (running) stopSignal() }, SESSION_LIMIT_MS)
            if (mode == "STROBE") runStrobe() else runSos()
        } catch (error: Exception) {
            Log.e(TAG, "Unable to start signal", error)
            stopSignal()
        }
    }

    private fun runStrobe() {
        if (!running || mode != "STROBE") return
        val halfCycleMs = (1000L / (strobeHz * 2)).coerceAtLeast(1L)
        setTorch(true)
        handler.postDelayed({
            if (!running || mode != "STROBE") return@postDelayed
            setTorch(false)
            handler.postDelayed({ runStrobe() }, halfCycleMs)
        }, halfCycleMs)
    }

    private fun runSos() {
        if (!running || mode != "SOS") return
        val unit = 250L
        val pattern = mutableListOf<Pair<Boolean, Long>>()
        listOf("...", "---", "...").forEach { letter ->
            letter.forEachIndexed { index, symbol ->
                pattern += true to (if (symbol == '.') unit else unit * 3)
                pattern += false to (if (index == letter.lastIndex) unit * 3 else unit)
            }
        }
        pattern[pattern.lastIndex] = false to (unit * 7)
        playSosStep(pattern, 0)
    }

    private fun playSosStep(pattern: List<Pair<Boolean, Long>>, index: Int) {
        if (!running || mode != "SOS") return
        if (index >= pattern.size) { runSos(); return }
        val (on, duration) = pattern[index]
        setTorch(on)
        handler.postDelayed({ playSosStep(pattern, index + 1) }, duration)
    }

    private fun setTorch(enabled: Boolean) {
        try { cameraId?.let { cameraManager.setTorchMode(it, enabled) } }
        catch (error: Exception) { Log.e(TAG, "Torch operation failed", error); stopSignal() }
    }

    private fun stopPatternOnly() {
        running = false
        handler.removeCallbacksAndMessages(null)
        try { cameraId?.let { cameraManager.setTorchMode(it, false) } } catch (_: Exception) { }
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    private fun stopSignal() {
        stopPatternOnly()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, SignalService::class.java).setAction(ACTION_STOP)
        val stopPending = PendingIntent.getService(this, 2, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val openPending = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle("PHOTON • $mode active")
            .setContentText("Auto-stops after 3 minutes. Tap STOP to end sooner.")
            .setContentIntent(openPending)
            .addAction(Notification.Action.Builder(null, "STOP", stopPending).build())
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() { stopPatternOnly(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
