package mo.refaai.brickbreacker.game

import androidx.compose.ui.geometry.Offset

data class BrickBreaker(
    val position: Offset,
    val direction: Offset,
    val radius: Float
)