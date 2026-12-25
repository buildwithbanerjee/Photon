package com.photon.signal

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private val Ink = Color(0xFF080D14)
private val Panel = Color(0xFF121D2A)
private val Cyan = Color(0xFF53E0E8)
private val Muted = Color(0xFF91A4B8)

class MainActivity : ComponentActivity() {
    private var pendingMode: String? = null
    private var pendingStrobeHz: Int = 5

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val mode = pendingMode
        pendingMode = null
        if (granted && mode != null) launchSignal(mode, pendingStrobeHz)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNeededPermissions()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Ink, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
                PhotonHome(::startSignal, ::stopSignal)
            }
        }
    }

    private fun requestNeededPermissions() {
        val permissions = buildList {
            if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) add(Manifest.permission.CAMERA)
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (permissions.isNotEmpty()) permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun startSignal(mode: String, strobeHz: Int) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            pendingMode = mode
            pendingStrobeHz = strobeHz
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            return
        }
        launchSignal(mode, strobeHz)
    }

    private fun launchSignal(mode: String, strobeHz: Int) {
        val intent = Intent(this, SignalService::class.java).apply {
            action = SignalService.ACTION_START
            putExtra(SignalService.EXTRA_MODE, mode)
            putExtra(SignalService.EXTRA_STROBE_HZ, strobeHz)
        }
        ContextCompat.startForegroundService(this, intent)
    }

    private fun stopSignal() {
        startService(Intent(this, SignalService::class.java).setAction(SignalService.ACTION_STOP))
    }
}

@Composable
private fun PhotonHome(onStart: (String, Int) -> Unit, onStop: () -> Unit) {
    var active by remember { mutableStateOf<String?>(null) }
    var strobeHz by remember { mutableFloatStateOf(5f) }
    Surface(Modifier.fillMaxSize(), color = Ink) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.size(38.dp).background(Cyan.copy(alpha = .13f), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.FlashOn, null, tint = Cyan) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("PHOTON", fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("OPTICAL SIGNAL SYSTEM", fontSize = 9.sp, color = Muted, letterSpacing = 2.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("v0.2.0", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(34.dp))
            Text("LIGHT. WITH INTENT.", color = Cyan, fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(if (active == null) "Ready to signal" else "$active SIGNAL ACTIVE", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Choose a transmission mode", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(28.dp))
            ModeCard("SOS", "International Morse distress signal", "···  ━━━  ···  •  REPEATING", { Icon(Icons.Default.Sos, null, tint = Cyan, modifier = Modifier.size(28.dp)) }, active == "SOS") { active = "SOS"; onStart("SOS", strobeHz.toInt()) }
            Spacer(Modifier.height(14.dp))
            ModeCard("STROBE", "Rapid, repeating ON / OFF pulses", "${strobeHz.toInt()} PULSES PER SECOND", { Icon(Icons.Default.FlashOn, null, tint = Cyan, modifier = Modifier.size(28.dp)) }, active == "STROBE") { active = "STROBE"; onStart("STROBE", strobeHz.toInt()) }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("STROBE SPEED", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.weight(1f))
                Text("${strobeHz.toInt()} Hz", color = Cyan, fontWeight = FontWeight.Bold)
            }
            Slider(value = strobeHz, onValueChange = { strobeHz = it }, valueRange = 2f..8f, steps = 5, enabled = active != "STROBE")
            Text("2–8 Hz • Stop the signal before changing speed.", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.weight(1f))
            Button(onClick = { active = null; onStop() }, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB93845), contentColor = Color.White)) {
                Icon(Icons.Default.FlashlightOff, null); Spacer(Modifier.width(10.dp)); Text("STOP SIGNAL", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("Sessions automatically stop after 3 minutes.", color = Muted, fontSize = 10.sp)
            Text("Flashing lights may affect photosensitive people. Never aim at eyes or drivers.", color = Muted, fontSize = 10.sp)
            Text("LOCAL OPERATION • NO INTERNET REQUIRED", color = Color(0xFF53677B), fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun ModeCard(title: String, subtitle: String, detail: String, icon: @Composable () -> Unit, selected: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFF17313B) else Panel), border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Cyan else Color(0xFF223244))) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).background(Cyan.copy(alpha = .10f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) { icon() }
            Spacer(Modifier.width(15.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(7.dp))
                Text(detail, color = Cyan, fontSize = 10.sp, letterSpacing = 1.sp)
            }
            Text(if (selected) "ON" else "›", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}
