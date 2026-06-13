package mo.refaai.brickbreacker

import androidx.compose.runtime.Composable
import mo.refaai.brickbreacker.game.Game
import mo.refaai.brickbreacker.theme.GameTheme

@Composable
fun App(onClose: () -> Unit) {
    GameTheme {
        Game(onClose = onClose)
    }
}