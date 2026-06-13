package mo.refaai.brickbreacker.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect


@Composable
fun Game(vm: GameViewModel = koinViewModel(), onClose: () -> Unit) {
    val state by vm.collectAsState()
    val density = LocalDensity.current
    vm.collectSideEffect {
        when (it) {
            GameSideEffects.CloseGame -> onClose()
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        var fps: Float
        focusRequester.requestFocus()
        var lastTime = System.nanoTime()
        while (true) {
            withFrameNanos { now ->
                val delta = (now - lastTime) / 1_000_000_000f
                lastTime = now
                fps = 1f / delta
                vm.onUpdate(delta = delta, fps = fps, state = state)
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(color = Color.Black)) {

        Canvas(
            modifier = Modifier.fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .onSizeChanged { size ->
                    with(density) {
                        vm.handleWindowSize(
                            Size(size.width.toDp().value, size.height.toDp().value)
                        )
                    }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val position = event.changes.first().position
                            vm.handleMouseMovement(position)
                        }
                    }
                }
                .onKeyEvent { keyEvent ->
                    vm.handleKeyboardInput(keyEvent)
                },

            onDraw = {
                state.bricks.forEach { brick ->
                    drawRect(color = brick.color, topLeft = brick.position, size = brick.size)
                }
                drawCircle(
                    radius = state.brickBreaker.radius,
                    brush = Brush.horizontalGradient(colors = listOf(Color.Red, Color.Red)),
                    center = state.brickBreaker.position,
                )
                drawRect(
                    color = Color.White,
                    topLeft = state.paddle.position,
                    size = state.paddle.size
                )
            }

        )
        if (state.devMode) {
            logs(state)
        }
        GameHeader(state)
        if (state.isPause) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Paused", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


@Composable
fun logs(state: GameState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
        Column(modifier = Modifier.background(color = Color(0xD3322E2E))) {
            Text(
                text = "Total bricks: ${state.bricks.size}",
                fontSize = MaterialTheme.typography.labelMedium.fontSize,
                color = Color.Yellow
            )
            Text(
                text = "Lives: ${state.lives}",
                fontSize = MaterialTheme.typography.labelMedium.fontSize,
                color = Color.Yellow
            )
            Text(
                text = "Ball position: ${state.brickBreaker.position}",
                fontSize = MaterialTheme.typography.labelMedium.fontSize,
                color = Color.Yellow
            )
            Text(
                text = "Ball direction: ${state.brickBreaker.direction}",
                fontSize = MaterialTheme.typography.labelMedium.fontSize,
                color = Color.Yellow
            )
        }
    }
}

@Composable
fun GameHeader(state: GameState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) {
        Column {
            Row {
                repeat(state.lives) {
                    Box(
                        modifier = Modifier.padding(end = 10.dp).size(20.dp)
                            .background(Color.Red, shape = CircleShape)
                    )
                }
                repeat(MAX_LIVES - state.lives) {
                    Box(
                        modifier = Modifier.padding(end = 10.dp).size(20.dp)
                            .background(Color.Gray, shape = CircleShape)
                    )
                }
            }
            Text(
                text = "Score: ${state.score}",
                fontSize = MaterialTheme.typography.headlineLarge.fontSize,
                color = Color.Yellow
            )
        }
    }
}