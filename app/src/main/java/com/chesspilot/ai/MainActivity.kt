package com.chesspilot.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChessPilotApp() }
    }
}

@Composable
private fun ChessPilotApp() {
    var running by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var status by remember { mutableStateOf("Локальная шахматная доска · прототип") }
    val initialBoard = listOf(
        listOf("♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜"),
        List(8) { "♟" }, List(8) { "" }, List(8) { "" },
        List(8) { "" }, List(8) { "" }, List(8) { "♙" },
        listOf("♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖")
    )
    var board by remember { mutableStateOf(initialBoard) }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF10151D)) {
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("CHESSPILOT AI", fontSize = 26.sp, fontWeight = FontWeight.Bold,
                    color = Color(0xFFE7EDF5))
                Spacer(Modifier.height(6.dp))
                Text(status, color = Color(0xFF9EADBE), fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))
                Column(Modifier.fillMaxWidth().aspectRatio(1f)
                    .border(2.dp, Color(0xFF65758A), RoundedCornerShape(4.dp))) {
                    for (row in 0..7) {
                        Row(Modifier.weight(1f)) {
                            for (col in 0..7) {
                                val light = (row + col) % 2 == 0
                                val isSelected = selected == (row to col)
                                Box(
                                    Modifier.weight(1f).fillMaxHeight()
                                        .background(if (isSelected) Color(0xFFE5C35B)
                                            else if (light) Color(0xFFE8DCC6) else Color(0xFF71869B))
                                        .clickable {
                                            selected = if (isSelected) null else row to col
                                            status = "Выбрана клетка " + ('a' + col) + (8 - row)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val piece = board[row][col]
                                    Text(piece, fontSize = 29.sp,
                                        color = if (piece in listOf("♔","♕","♖","♗","♘","♙"))
                                            Color(0xFFF9F7F1) else Color(0xFF18202A))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = {
                        running = !running
                        status = if (running) "Локальный режим запущен (демо)"
                            else "Локальный режим остановлен"
                    }) { Text(if (running) "STOP" else "START") }
                    OutlinedButton(onClick = {
                        board = initialBoard
                        selected = null
                        running = false
                        status = "Позиция сброшена"
                    }) { Text("RESET") }
                }
                Spacer(Modifier.height(12.dp))
                Text("Демо-интерфейс: правила ходов и шахматный движок пока не подключены.",
                    color = Color(0xFF9EADBE), fontSize = 12.sp)
            }
        }
    }
}
