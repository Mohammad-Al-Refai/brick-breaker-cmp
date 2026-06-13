package mo.refaai.brickbreacker.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.sqrt


data class Paddle(val size: Size, val position: Offset){
    fun isColliding(brickBreaker: BrickBreaker): Boolean {
        // Find the closest point on the brick to the circle center
        val closestX = brickBreaker.position.x.coerceIn(position.x, position.x + size.width)
        val closestY = brickBreaker.position.y.coerceIn(position.y, position.y + size.height)

        // Distance from circle center to the closest point
        val distX = brickBreaker.position.x - closestX
        val distY = brickBreaker.position.y - closestY
        val distance = sqrt(distX * distX + distY * distY)

        return distance <= brickBreaker.radius
    }
}
