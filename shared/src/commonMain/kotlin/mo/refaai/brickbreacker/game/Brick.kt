package mo.refaai.brickbreacker.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import java.util.UUID
import kotlin.math.abs
import kotlin.math.sqrt

data class Brick(
    val id: UUID = UUID.randomUUID(),
    val color: Color,
    val position: Offset,
    val size: Size
) {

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

    fun collisionSide(brickBreaker: BrickBreaker): CollisionSide {
        val closestX = brickBreaker.position.x.coerceIn(position.x, position.x + size.width)
        val closestY = brickBreaker.position.y.coerceIn(position.y, position.y + size.height)

        val distX = brickBreaker.position.x - closestX
        val distY = brickBreaker.position.y - closestY

        // Whichever axis has less overlap = that's the side hit
        return if (abs(distX) > abs(distY)) {
            if (distX > 0) CollisionSide.RIGHT else CollisionSide.LEFT
        } else {
            if (distY > 0) CollisionSide.BOTTOM else CollisionSide.TOP
        }
    }
}

enum class CollisionSide { TOP, BOTTOM, LEFT, RIGHT }