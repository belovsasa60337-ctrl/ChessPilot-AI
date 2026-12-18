package com.chesspilot.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import fr.axl_lvy.stockfish_multiplatform.Score
import fr.axl_lvy.stockfish_multiplatform.getStockfish
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Page = Color(0xFF10151D)
private val Panel = Color(0xFF1A2431)
private val Muted = Color(0xFFA8B5C5)
private val Accent = Color(0xFFE5C35B)
private val LightSquare = Color(0xFFE8DCC6)
private val DarkSquare = Color(0xFF71869B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChessPilotApp() }
    }
}

@Composable
private fun ChessPilotApp() {
    val board = remember { Board() }
    val scope = rememberCoroutineScope()
    var revision by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Square?>(null) }
    var history by remember { mutableStateOf(listOf<String>()) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Белые ходят. Выбери фигуру.") }
    var evaluation by remember { mutableStateOf("Оценка: ещё не рассчитана") }
    var bestLine by remember { mutableStateOf("") }

    fun squareAt(row: Int, col: Int): Square =
        Square.valueOf("${'a' + col}${8 - row}".uppercase())

    fun finishMove(move: Move) {
        board.doMove(move)
        history = history + move.toString()
        selected = null
        revision++
        status = gameStatus(board)
    }

    fun analyse(playBestMove: Boolean) {
        if (busy || board.isMated || board.isStaleMate || board.isDraw) return
        busy = true
        status = "Stockfish анализирует позицию…"
        val fen = board.fen
        scope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    val engine = getStockfish()
                    engine.setPosition(fen = fen)
                    engine.search(depth = 13)
                }
                val info = result.info.lastOrNull()
                evaluation = when (val score = info?.score) {
                    is Score.Cp -> {
                        val pawns = score.centipawns / 100.0
                        "Оценка со стороны хода: ${if (pawns > 0) "+" else ""}${"%.2f".format(java.util.Locale.US, pawns)}"
                    }
                    is Score.Mate -> "Мат через ${score.moves} полуходов"
                    else -> "Оценка получена, но движок не вернул число"
                }
                bestLine = "Лучший ход: ${result.bestMove}" +
                    (result.ponderMove?.let { " · ответ: $it" } ?: "")
                if (playBestMove && board.fen == fen) {
                    val legal = board.legalMoves().firstOrNull { it.toString() == result.bestMove }
                    if (legal != null) {
                        finishMove(legal)
                        status = "Stockfish сделал ход ${result.bestMove}. ${gameStatus(board)}"
                    } else {
                        status = "Движок вернул ход, который не найден среди легальных. Позиция не изменена."
                    }
                } else {
                    status = "Анализ завершён."
                }
            } catch (error: Exception) {
                status = "Не удалось запустить Stockfish: ${error.message ?: "неизвестная ошибка"}"
            } finally {
                busy = false
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize(), color = Page) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("CHESSPILOT AI", fontSize = 27.sp, fontWeight = FontWeight.Black,
                    color = Color(0xFFF0F4FA))
                Text("Локальная шахматная лаборатория", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))

                Card(colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(if (board.sideToMove == Side.WHITE) "Ход белых" else "Ход чёрных",
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(status, color = Muted, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))

                Column(
                    Modifier.fillMaxWidth().aspectRatio(1f)
                        .border(2.dp, Color(0xFF526477), RoundedCornerShape(5.dp))
                ) {
                    for (row in 0..7) {
                        Row(Modifier.weight(1f)) {
                            for (col in 0..7) {
                                val square = squareAt(row, col)
                                val piece = board.getPiece(square)
                                val legalTargets = if (selected == null) emptySet()
                                    else board.legalMoves().filter { it.from == selected }.map { it.to }.toSet()
                                val isSelected = selected == square
                                val isTarget = square in legalTargets
                                val base = if ((row + col) % 2 == 0) LightSquare else DarkSquare
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                        .background(
                                            when {
                                                isSelected -> Accent
                                                isTarget -> Color(0xFF9ABF83)
                                                else -> base
                                            }
                                        )
                                        .clickable {
                                            if (busy) return@clickable
                                            val current = selected
                                            if (current == null) {
                                                if (piece != Piece.NONE &&
                                                    piece.pieceSide == board.sideToMove) {
                                                    selected = square
                                                }
                                            } else {
                                                val chosen = board.legalMoves().firstOrNull {
                                                    it.from == current && it.to == square &&
                                                        (it.promotion == Piece.WHITE_QUEEN ||
                                                            it.promotion == Piece.BLACK_QUEEN ||
                                                            it.promotion == Piece.NONE)
                                                }
                                                if (chosen != null) {
                                                    finishMove(chosen)
                                                } else if (piece != Piece.NONE &&
                                                    piece.pieceSide == board.sideToMove) {
                                                    selected = square
                                                } else {
                                                    selected = null
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isTarget && piece == Piece.NONE) {
                                        Box(Modifier.size(9.dp).background(Color(0xAA263B2D), RoundedCornerShape(50)))
                                    } else if (piece != Piece.NONE) {
                                        Text(piece.fanSymbol, fontSize = 29.sp,
                                            color = if (piece.pieceSide == Side.WHITE)
                                                Color(0xFFFFFFFF) else Color(0xFF18202A))
                                    }
                                    if (row == 7) {
                                        Text(('a' + col).toString(), Modifier.align(Alignment.BottomEnd).padding(2.dp),
                                            fontSize = 8.sp, color = Color(0xFF303A45))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))

                Card(colors = CardDefaults.cardColors(containerColor = Panel),
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(evaluation, color = Color.White, fontWeight = FontWeight.SemiBold)
                        if (bestLine.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(bestLine, color = Accent, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { analyse(false) }, enabled = !busy,
                        modifier = Modifier.weight(1f)) {
                        Text(if (busy) "АНАЛИЗ…" else "АНАЛИЗ")
                    }
                    Button(onClick = { analyse(true) }, enabled = !busy,
                        modifier = Modifier.weight(1f)) {
                        Text("ХОД ИИ")
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        if (!busy && history.isNotEmpty()) {
                            board.undoMove()
                            history = history.dropLast(1)
                            selected = null
                            revision++
                            status = gameStatus(board)
                        }
                    }, enabled = !busy && history.isNotEmpty(), modifier = Modifier.weight(1f)) {
                        Text("ОТМЕНИТЬ")
                    }
                    OutlinedButton(onClick = {
                        if (!busy) {
                            board.loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
                            history = emptyList()
                            selected = null
                            evaluation = "Оценка: ещё не рассчитана"
                            bestLine = ""
                            revision++
                            status = "Новая партия. Белые ходят."
                        }
                    }, enabled = !busy, modifier = Modifier.weight(1f)) {
                        Text("НОВАЯ ПАРТИЯ")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Ходы: ${history.joinToString(" ").ifBlank { "пока нет" }}",
                    color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Text("Stockfish работает локально. Ходы применяются только на этой доске.",
                    color = Muted, fontSize = 11.sp)
                Text("v0.2.0 · API 36", color = Color(0xFF718096), fontSize = 10.sp)
            }
        }
    }
    @Suppress("UNUSED_EXPRESSION")
    revision
}

private fun gameStatus(board: Board): String = when {
    board.isMated -> "Мат. Партия завершена."
    board.isStaleMate -> "Пат. Ничья."
    board.isDraw -> "Ничья по правилам."
    board.isKingAttacked -> "Шах! " + if (board.sideToMove == Side.WHITE) "Белым" else "Чёрным" + " нужно ответить."
    else -> if (board.sideToMove == Side.WHITE) "Белые ходят." else "Чёрные ходят."
}
