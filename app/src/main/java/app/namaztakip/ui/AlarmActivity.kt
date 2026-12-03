package app.namaztakip.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.alarm.AlarmActionReceiver
import app.namaztakip.alarm.AlarmScheduler
import app.namaztakip.alarm.Notifications
import app.namaztakip.data.Vakit
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Kilit ekranının üstünde açılan tam ekran alarm. */
class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        render(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        render(intent)
    }

    private fun render(intent: Intent) {
        val vakit = intent.getStringExtra(AlarmActionReceiver.EXTRA_VAKIT)
            ?.let { runCatching { Vakit.valueOf(it) }.getOrNull() } ?: Vakit.IMSAK
        val date = intent.getStringExtra(AlarmActionReceiver.EXTRA_DATE) ?: ""
        val timeText = intent.getStringExtra(AlarmActionReceiver.EXTRA_TIME_TEXT) ?: ""
        val minutes = intent.getIntExtra("minutes", 0)
        val now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

        setContent {
            AppTheme {
                Column(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF0B2E22), Color(0xFF1B5E45), Color(0xFF2E7D5B))))
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(now, color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Light)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        Notifications.alarmTitle(vakit, minutes),
                        color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Text("${vakit.label}: $timeText", color = Color.White.copy(alpha = 0.8f), fontSize = 18.sp)
                    Spacer(Modifier.height(64.dp))
                    Button(
                        onClick = { finishAlarm() },
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF1B5E45)),
                    ) { Text("Kapat", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            AlarmScheduler.snooze(this@AlarmActivity, vakit, date, timeText)
                            finishAlarm()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                    ) { Text("5 dk ertele", color = Color.White, fontSize = 18.sp) }
                }
            }
        }
    }

    private fun finishAlarm() {
        Notifications.cancel(this, Notifications.ID_ALARM)
        finish()
    }
}
