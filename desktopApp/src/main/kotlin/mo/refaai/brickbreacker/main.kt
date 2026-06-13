package mo.refaai.brickbreacker

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import mo.refaai.brickbreacker.di.initKoin

fun main() {
    initKoin()
    application {
        Window(
            resizable = false,
            alwaysOnTop = true,
            onCloseRequest = ::exitApplication,
            state = rememberWindowState(
                placement = WindowPlacement.Fullscreen
            ),
            title = "SimpleGame",
        ) {
            App(::exitApplication)
        }
    }
}