package mo.refaai.brickbreacker.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color


fun getLevel(window: Size): List<Brick> {
    val cols = 15
    val rows = 8
    val padding = 8f
    val topOffset = 80f

    val brickWidth = (window.width - padding * (cols + 1)) / cols
    val brickHeight = 30f

    val colors = listOf(
        Color(0xFFFF9800), // red
        Color(0xDDFF9800), // pink
        Color(0xB4FF9800), // purple
        Color(0xB5FF9800), // indigo
        Color(0x81FF9800), // blue
        Color(0x6DFF9800), // green
        Color(0x4BFF9800), // orange
        Color(0x2DFF9800), // yellow
    )

    val bricks = mutableListOf<Brick>()

    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val x = padding + col * (brickWidth + padding)
            val y = topOffset + row * (brickHeight + padding)
            bricks.add(
                Brick(
                    color = colors[row % colors.size],
                    position = Offset(x, y),
                    size = Size(brickWidth, brickHeight)
                )
            )
        }
    }

    return bricks
}