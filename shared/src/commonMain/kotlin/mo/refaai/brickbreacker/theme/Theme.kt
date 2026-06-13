package mo.refaai.brickbreacker.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun GameTheme(content: @Composable () -> Unit) = MaterialTheme(
    typography = GameTypography(),
    content = content
)