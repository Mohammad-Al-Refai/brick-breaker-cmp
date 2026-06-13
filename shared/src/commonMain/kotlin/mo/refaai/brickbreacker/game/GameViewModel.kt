package mo.refaai.brickbreacker.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.orbitmvi.orbit.Container
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.container
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.sqrt

data class GameState(
    val score: Int,
    val brickBreaker: BrickBreaker,
    val bricks: List<Brick>,
    val windowSize: Size,
    val isPause: Boolean,
    val paddle: Paddle,
    val isGameStart: Boolean
)

sealed class GameSideEffects {
    data object CloseGame : GameSideEffects()
}

class GameViewModel : ViewModel(), ContainerHost<GameState, GameSideEffects> {
    override val container: Container<GameState, GameSideEffects> =
        viewModelScope.container(
            GameState(
                score = 0,
                isGameStart = false,
                isPause = true,

                brickBreaker = BrickBreaker(
                    radius = 10f,
                    position = Offset(x = 200f, y = 900f),
                    direction = Offset(
                        x = 300f,
                        y = -300f
                    )
                ),
                bricks = emptyList(),
                paddle = Paddle(size = Size(width = 150f, height = 10f), position = Offset.Zero),
                windowSize = Size(
                    width = 0f,
                    height = 0f
                )
            )
        )

    fun handleWindowSize(size: Size) {
        intent {
            reduce {
                state.copy(
                    windowSize = size,
                    bricks = getLevel(size),
                    paddle = state.paddle.copy(position = state.paddle.position.copy(y = size.height - 50f))
                )
            }
        }

    }

    fun onUpdate(delta: Float, fps: Float, state: GameState) {
        if (state.isPause) return
        handleBrickBreaker(state = state, delta = delta)
    }


    private fun handleBrickBreaker(state: GameState, delta: Float) {
        val windowSize = state.windowSize
        var position = state.brickBreaker.position
        var direction = state.brickBreaker.direction
        val radius = state.brickBreaker.radius

        //  Move first
        position += direction * delta

        // Check brick collisions
        val bricksToRemove = mutableListOf<Brick>()
        state.bricks.forEach { brick ->
            if (brick.isColliding(state.brickBreaker.copy(position = position))) {
                bricksToRemove.add(brick)
                if (bricksToRemove.size == 1) {
                    direction =
                        when (brick.collisionSide(state.brickBreaker.copy(position = position))) {
                            CollisionSide.TOP, CollisionSide.BOTTOM -> direction.copy(y = -direction.y)
                            CollisionSide.LEFT, CollisionSide.RIGHT -> direction.copy(x = -direction.x)
                        }
                }
            }
            val paddle = state.paddle
            val updatedBall = state.brickBreaker.copy(position = position)

            if (paddle.isColliding(updatedBall)) {
                // Push ball above paddle to prevent sticking
                position = position.copy(y = paddle.position.y - state.brickBreaker.radius)

                val hitPoint =
                    (position.x - (paddle.position.x + paddle.size.width / 2)) / (paddle.size.width / 2)
                val speed = sqrt(direction.x * direction.x + direction.y * direction.y)

                // Ensure minimum x speed so ball doesn't go straight up forever
                val xSpeed = hitPoint * speed
                val clampedX =
                    if (abs(xSpeed) < 50f) 50f * sign(xSpeed.takeIf { it != 0f } ?: 1f) else xSpeed

                direction = Offset(
                    x = clampedX,
                    y = -abs(direction.y)
                )
            }
        }

        // Check bounds and clamp
        if (position.x + radius > windowSize.width) {
            position = position.copy(x = windowSize.width - radius)
            direction = direction.copy(x = -direction.x)
        } else if (position.x - radius < 0f) {
            position = position.copy(x = radius)
            direction = direction.copy(x = -direction.x)
        }

        if (position.y + radius > windowSize.height) {
            position = position.copy(y = windowSize.height - radius)
            direction = direction.copy(y = -direction.y)
        } else if (position.y - radius < 0f) {
            position = position.copy(y = radius)
            direction = direction.copy(y = -direction.y)
        }

        // update state
        intent {
            reduce {
                state.copy(
                    bricks = state.bricks.minus(bricksToRemove.toSet()),
                    brickBreaker = state.brickBreaker.copy(
                        position = position,
                        direction = direction
                    )
                )
            }
        }
    }


    fun handleKeyboardInput(ke: KeyEvent): Boolean {
        intent {
            when (ke.type) {
                KeyEventType.KeyUp -> handleKey(ke.key)
            }
        }
        return true
    }

    private fun handleKey(key: Key) {
        when (key) {
            Key.Spacebar -> intent {
                reduce {
                    state.copy(isGameStart = true)
                }
            }

            Key.P -> intent {
                reduce {
                    state.copy(isPause = !state.isPause)
                }
            }

            Key.Escape -> intent {
                postSideEffect(GameSideEffects.CloseGame)
            }
        }
    }

    fun handleMouseMovement(offset: Offset) {
        if (container.stateFlow.value.isPause) return
        intent {
            reduce {
                state.copy(paddle = state.paddle.copy(position = state.paddle.position.copy(x = offset.x)))
            }
        }

    }
}