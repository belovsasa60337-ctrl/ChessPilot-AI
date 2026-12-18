package com.chesspilot.ai

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.media.projection.MediaProjectionManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF071321)
private val Panel = Color(0xFF122235)
private val Panel2 = Color(0xFF192D42)
private val Gold = Color(0xFFF5B82E)
private val Cyan = Color(0xFF00D5FF)
private val Soft = Color(0xFFA8B8C9)

class MainActivity : ComponentActivity() {
    private var status by mutableStateOf("Готов к запуску. Сначала разреши плавающее окно.")
    private val projectionRequest = 4107

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Gold, secondary = Cyan, background = Night, surface = Panel,
                onPrimary = Night, onBackground = Color.White, onSurface = Color.White
            )) {
                Surface(Modifier.fillMaxSize(), color = Night) {
                    Column(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(listOf(Color(0xFF10243A), Night))
                        ).padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(17.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(58.dp).background(Panel2, RoundedCornerShape(18.dp))
                                    .border(1.dp, Gold.copy(alpha = .7f), RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) { Text("♞", color = Gold, fontSize = 39.sp) }
                            Spacer(Modifier.width(13.dp))
                            Column(Modifier.weight(1f)) {
                                Text("CHESSPILOT", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                                Text("AI CHESS ASSISTANT", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            }
                            Box(Modifier.size(10.dp).background(Cyan, CircleShape))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("Твой шахматный", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Text("помощник на экране", color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Text("Распознавание позиции и подсказки ходов поверх шахматного приложения.", color = Soft, fontSize = 13.sp, lineHeight = 19.sp)
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Panel),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("♟", color = Gold, fontSize = 22.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("ПАНЕЛЬ АНАЛИЗА", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    Spacer(Modifier.weight(1f))
                                    Text("ПРОТОТИП", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                // A small visual preview, clearly labelled as a concept rather than live analysis.
                                Column(
                                    Modifier.fillMaxWidth().background(Color(0xFF0A1928), RoundedCornerShape(15.dp)).padding(13.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text("ПРИМЕР ПОДСКАЗКИ", color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("♘", color = Gold, fontSize = 34.sp)
                                        Text("  ━━━━━━━▶  ", color = Cyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                        Text("♙", color = Color.White, fontSize = 32.sp)
                                    }
                                    Text("Здесь будет отображаться лучший ход после распознавания доски.", color = Soft, fontSize = 11.sp)
                                }
                                Text("Текущий статус", color = Soft, fontSize = 11.sp)
                                Text(status, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }

                        Button(
                            onClick = { requestOverlayAndContinue() },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Panel2, contentColor = Cyan)
                        ) { Text("РАЗРЕШИТЬ ПЛАВАЮЩЕЕ ОКНО", fontWeight = FontWeight.Bold, fontSize = 12.sp) }

                        Button(
                            onClick = { requestScreenCapture() },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night)
                        ) { Text("ЗАПУСТИТЬ CHESSPILOT  ↗", fontWeight = FontWeight.Black, fontSize = 13.sp) }

                        OutlinedButton(
                            onClick = {
                                stopService(Intent(this@MainActivity, CaptureOverlayService::class.java))
                                status = "Помощник остановлен."
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Soft)
                        ) { Text("ОСТАНОВИТЬ ПОМОЩНИК") }

                        Spacer(Modifier.weight(1f))
                        Text(
                            "ВАЖНО: захват экрана и плавающая панель работают отдельно от распознавания. Автоматический анализ фигур и реальные стрелки ещё не подключены.",
                            color = Soft.copy(alpha = .78f), fontSize = 10.sp, lineHeight = 15.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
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
        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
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
                status = "Захват экрана запущен. Переключись в шахматное приложение."
            } else status = "Захват экрана не разрешён. Попробуй ещё раз."
        }
    }
}
