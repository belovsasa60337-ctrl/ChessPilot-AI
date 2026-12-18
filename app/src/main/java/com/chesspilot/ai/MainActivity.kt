package com.chesspilot.ai

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF10151D)
private val Panel = Color(0xFF1A2431)
private val Accent = Color(0xFFE5C35B)
private val Muted = Color(0xFFA8B5C5)

class MainActivity : ComponentActivity() {
    private var status by mutableStateOf("Сначала разреши плавающее окно, затем запусти захват экрана.")
    private val projectionRequest = 4107

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(22.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("CHESSPILOT AI", color = Color.White, fontSize = 29.sp,
                            fontWeight = FontWeight.Black)
                        Text("Экранный шахматный помощник", color = Muted, fontSize = 14.sp)
                        Spacer(Modifier.height(28.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Panel),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text("Как это работает", color = Accent, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "1. Разреши отображение поверх других приложений.\n" +
                                    "2. Запусти захват экрана и подтверди системный запрос Android.\n" +
                                    "3. Открой шахматное приложение.\n" +
                                    "4. Нажми плавающую кнопку ChessPilot, чтобы получить кадр экрана.",
                                    color = Color.White, lineHeight = 22.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = { requestOverlayAndContinue() },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("РАЗРЕШИТЬ ПЛАВАЮЩЕЕ ОКНО") }
                        Button(
                            onClick = { requestScreenCapture() },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("ЗАПУСТИТЬ ПОМОЩНИК") }
                        OutlinedButton(
                            onClick = { stopService(Intent(this@MainActivity, CaptureOverlayService::class.java)); status = "Помощник остановлен." },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("ОСТАНОВИТЬ") }
                        Spacer(Modifier.height(18.dp))
                        Text(status, color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Текущий этап: захват экрана и плавающая панель. Распознавание доски и подсказки ходов ещё предстоит добавить.",
                            color = Muted, fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    private fun requestOverlayAndContinue() {
        if (Settings.canDrawOverlays(this)) {
            status = "Разрешение на плавающее окно уже выдано."
            return
        }
        status = "Выдай ChessPilot разрешение «Поверх других приложений» и вернись сюда."
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun requestScreenCapture() {
        if (!Settings.canDrawOverlays(this)) {
            status = "Сначала выдай разрешение на плавающее окно."
            requestOverlayAndContinue()
            return
        }
        val manager = getSystemService(MediaProjectionManager::class.java)
        startActivityForResult(manager.createScreenCaptureIntent(), projectionRequest)
    }

    @Deprecated("Uses the platform MediaProjection consent activity result.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == projectionRequest) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                val serviceIntent = Intent(this, CaptureOverlayService::class.java).apply {
                    putExtra(CaptureOverlayService.EXTRA_RESULT_CODE, resultCode)
                    putExtra(CaptureOverlayService.EXTRA_RESULT_DATA, data)
                }
                startForegroundService(serviceIntent)
                status = "Помощник запущен. Переключись в шахматное приложение."
            } else {
                status = "Захват экрана не разрешён. Его можно запустить повторно."
            }
        }
    }
}
