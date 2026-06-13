package mo.refaai.brickbreacker

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import mo.refaai.brickbreacker.game.Game

@Composable
fun App(onClose: () -> Unit) {
    MaterialTheme {
        Game(onClose = onClose)
    }
}