package com.synervoz.djapp

import android.content.Context
import com.synervoz.switchboard.sdk.Switchboard
import java.io.File
import kotlin.math.cos

/**
 * Two-deck DJ audio engine built on the SwitchboardSDK v3 JSON API.
 *
 * The audio graph is described declaratively as JSON and created via
 * [Switchboard.createEngine]; individual nodes are then controlled at runtime by
 * their string id through [Switchboard.callAction] / [Switchboard.setValue] /
 * [Switchboard.getValue]. Each deck is a chain of
 * `AdvancedAudioPlayer -> Gain -> Compressor -> Flanger -> Reverb -> Filter`, and
 * both decks are summed by a single `Mixer` into the output.
 */
class MainAudioEngine(private val context: Context) {

    private val engineId: String

    init {
        val result = Switchboard.createEngine(GRAPH_JSON)
        if (result.isError) {
            throw RuntimeException("Failed to create audio engine: ${result.error}")
        }
        engineId = result.value!!

        // Loop both decks and keep deck B beat-synced to deck A (v2 parity).
        Switchboard.setValue(PLAYER_A, "isLoopingEnabled", true)
        Switchboard.setValue(PLAYER_B, "isLoopingEnabled", true)
        Switchboard.callAction(PLAYER_A, "setNodeToSyncWith", mapOf("nodeId" to PLAYER_B))

        Switchboard.callAction(engineId, "start")
    }

    val isPlaying: Boolean
        get() = readBoolean(PLAYER_A, "isPlaying") || readBoolean(PLAYER_B, "isPlaying")

    fun startPlayback() {
        // The master deck starts normally; the other starts synchronized to it.
        if (readBoolean(PLAYER_A, "isMaster")) {
            Switchboard.callAction(PLAYER_A, "play")
            Switchboard.callAction(PLAYER_B, "playSynchronized")
        } else {
            Switchboard.callAction(PLAYER_A, "playSynchronized")
            Switchboard.callAction(PLAYER_B, "play")
        }
    }

    fun pausePlayback() {
        Switchboard.callAction(PLAYER_A, "pause")
        Switchboard.callAction(PLAYER_B, "pause")
    }

    fun loadA(assetName: String) = load(PLAYER_A, assetName)

    fun loadB(assetName: String) = load(PLAYER_B, assetName)

    fun setBeatGridInformationA(originalBPM: Double, firstBeatMs: Double) =
        setBeatGrid(PLAYER_A, originalBPM, firstBeatMs)

    fun setBeatGridInformationB(originalBPM: Double, firstBeatMs: Double) =
        setBeatGrid(PLAYER_B, originalBPM, firstBeatMs)

    /**
     * Equal-power-ish crossfade between the two decks. Also assigns beat-sync master
     * control to whichever deck the fader is closer to, matching the v2 behavior.
     */
    fun setCrossfader(crossfaderPosition: Float, volumeA: Float, volumeB: Float) {
        Switchboard.setValue(GAIN_A, "gain", (volumeA * cos(Math.PI / 2 * crossfaderPosition)).toFloat())
        Switchboard.setValue(GAIN_B, "gain", (volumeB * cos(Math.PI / 2 * (1 - crossfaderPosition))).toFloat())
        Switchboard.setValue(PLAYER_A, "isMaster", crossfaderPosition <= 0.5f)
    }

    fun getPlaybackRateA(): Float = readDouble(PLAYER_A, "playbackRate").toFloat()

    fun getPlaybackRateB(): Float = readDouble(PLAYER_B, "playbackRate").toFloat()

    fun setPlaybackRateA(rate: Float) {
        Switchboard.setValue(PLAYER_A, "playbackRate", rate.toDouble())
    }

    fun setPlaybackRateB(rate: Float) {
        Switchboard.setValue(PLAYER_B, "playbackRate", rate.toDouble())
    }

    fun setVolumeA(volume: Float) {
        Switchboard.setValue(GAIN_A, "gain", volume)
    }

    fun setVolumeB(volume: Float) {
        Switchboard.setValue(GAIN_B, "gain", volume)
    }

    fun enableCompressorA(enable: Boolean) = Switchboard.setValue(COMPRESSOR_A, "enabled", enable)

    fun enableFlangerA(enable: Boolean) = Switchboard.setValue(FLANGER_A, "enabled", enable)

    fun enableReverbA(enable: Boolean) = Switchboard.setValue(REVERB_A, "enabled", enable)

    fun enableFilterA(enable: Boolean) = Switchboard.setValue(FILTER_A, "enabled", enable)

    fun enableCompressorB(enable: Boolean) = Switchboard.setValue(COMPRESSOR_B, "enabled", enable)

    fun enableFlangerB(enable: Boolean) = Switchboard.setValue(FLANGER_B, "enabled", enable)

    fun enableReverbB(enable: Boolean) = Switchboard.setValue(REVERB_B, "enabled", enable)

    fun enableFilterB(enable: Boolean) = Switchboard.setValue(FILTER_B, "enabled", enable)

    fun close() {
        Switchboard.callAction(engineId, "stop")
        Switchboard.destroyEngine(engineId)
    }

    private fun load(playerId: String, assetName: String) {
        val file = copyAssetToCache(assetName)
        Switchboard.callAction(playerId, "open", mapOf("path" to file.absolutePath))
    }

    private fun setBeatGrid(playerId: String, originalBPM: Double, firstBeatMs: Double) {
        Switchboard.callAction(
            playerId,
            "setBeatGridInformation",
            mapOf("originalBPM" to originalBPM, "firstBeatMs" to firstBeatMs)
        )
    }

    private fun readBoolean(objectId: String, key: String): Boolean {
        val result = Switchboard.getValue(objectId, key)
        return if (result.isError) false else (result.value as? Boolean ?: false)
    }

    private fun readDouble(objectId: String, key: String): Double {
        val result = Switchboard.getValue(objectId, key)
        return if (result.isError) 0.0 else (result.value as? Number)?.toDouble() ?: 0.0
    }

    /**
     * The v3 AdvancedAudioPlayer opens files by path, so we materialize the bundled
     * asset into the app cache once and open it from there.
     */
    private fun copyAssetToCache(assetName: String): File {
        val outFile = File(context.cacheDir, assetName)
        if (!outFile.exists()) {
            context.assets.open(assetName).use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            }
        }
        return outFile
    }

    companion object {
        private const val PLAYER_A = "playerA"
        private const val PLAYER_B = "playerB"
        private const val GAIN_A = "gainA"
        private const val GAIN_B = "gainB"
        private const val COMPRESSOR_A = "compressorA"
        private const val COMPRESSOR_B = "compressorB"
        private const val FLANGER_A = "flangerA"
        private const val FLANGER_B = "flangerB"
        private const val REVERB_A = "reverbA"
        private const val REVERB_B = "reverbB"
        private const val FILTER_A = "filterA"
        private const val FILTER_B = "filterB"

        private val GRAPH_JSON = """
            {
              "type": "Realtime",
              "config": {
                "graph": {
                  "nodes": [
                    { "id": "playerA", "type": "Superpowered.AdvancedAudioPlayer" },
                    { "id": "gainA", "type": "Gain" },
                    { "id": "compressorA", "type": "Superpowered.Compressor" },
                    { "id": "flangerA", "type": "Superpowered.Flanger" },
                    { "id": "reverbA", "type": "Superpowered.Reverb" },
                    { "id": "filterA", "type": "Superpowered.Filter" },
                    { "id": "playerB", "type": "Superpowered.AdvancedAudioPlayer" },
                    { "id": "gainB", "type": "Gain" },
                    { "id": "compressorB", "type": "Superpowered.Compressor" },
                    { "id": "flangerB", "type": "Superpowered.Flanger" },
                    { "id": "reverbB", "type": "Superpowered.Reverb" },
                    { "id": "filterB", "type": "Superpowered.Filter" },
                    { "id": "mixer", "type": "Mixer" }
                  ],
                  "connections": [
                    { "sourceNode": "playerA", "destinationNode": "gainA" },
                    { "sourceNode": "gainA", "destinationNode": "compressorA" },
                    { "sourceNode": "compressorA", "destinationNode": "flangerA" },
                    { "sourceNode": "flangerA", "destinationNode": "reverbA" },
                    { "sourceNode": "reverbA", "destinationNode": "filterA" },
                    { "sourceNode": "filterA", "destinationNode": "mixer" },
                    { "sourceNode": "playerB", "destinationNode": "gainB" },
                    { "sourceNode": "gainB", "destinationNode": "compressorB" },
                    { "sourceNode": "compressorB", "destinationNode": "flangerB" },
                    { "sourceNode": "flangerB", "destinationNode": "reverbB" },
                    { "sourceNode": "reverbB", "destinationNode": "filterB" },
                    { "sourceNode": "filterB", "destinationNode": "mixer" },
                    { "sourceNode": "mixer", "destinationNode": "outputNode" }
                  ]
                }
              }
            }
        """.trimIndent()
    }
}
