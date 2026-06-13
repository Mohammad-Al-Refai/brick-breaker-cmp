package mo.refaai.brickbreacker.services

import brickbreacker.shared.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

private val clips = mutableMapOf<String, Clip>()

actual suspend fun playSound(path: String) {
    val clip = clips.getOrPut(path) {
        val bytes = Res.readBytes(path)
        val stream = withContext(Dispatchers.IO) {
            AudioSystem.getAudioInputStream(bytes.inputStream().buffered())
        }
        AudioSystem.getClip().also {
            withContext(Dispatchers.IO) { it.open(stream) }
        }
    }
    clip.stop()
    clip.framePosition = 0
    clip.start()
}