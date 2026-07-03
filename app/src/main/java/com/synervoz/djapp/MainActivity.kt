package com.synervoz.djapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.synervoz.switchboard.sdk.Switchboard
import com.synervoz.switchboardsuperpowered.SuperpoweredExtension

class MainActivity : ComponentActivity() {

    private lateinit var audioEngine: MainAudioEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullScreen()

        SuperpoweredExtension.load()
        Switchboard.initialize(
            this,
            "Your client ID",
            "Your client secret",
            mapOf("Superpowered" to mapOf("superpoweredLicenseKey" to "ExampleLicenseKey-WillExpire-OnNextUpdate")),
        )

        audioEngine = MainAudioEngine(this)
        audioEngine.loadA("lycka.mp3")
        audioEngine.loadB("nuyorica.m4a")
        audioEngine.setBeatGridInformationA(126.0, 353.0)
        audioEngine.setBeatGridInformationB(123.0, 40.0)
        audioEngine.setCrossfader(0f, 1f, 1f)

        setContent {
            DjAppTheme {
                DjScreen(audioEngine)
            }
        }
    }

    override fun onDestroy() {
        audioEngine.close()
        super.onDestroy()
    }

    private fun enableImmersiveFullScreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
private fun DjScreen(engine: MainAudioEngine) {
    var volumeA by remember { mutableStateOf(1f) }
    var volumeB by remember { mutableStateOf(1f) }
    var crossfader by remember { mutableStateOf(0f) }
    var isPlaying by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 2.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.switchboard_sdk_logo_text),
            contentDescription = "Switchboard SDK",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .padding(vertical = 5.dp),
        )

        Row(modifier = Modifier.fillMaxWidth().weight(5f)) {
            Deck(
                modifier = Modifier.weight(1f),
                initialRate = engine.getPlaybackRateA(),
                volume = volumeA,
                onRateChange = engine::setPlaybackRateA,
                onVolumeChange = { volumeA = it; engine.setVolumeA(it) },
                onCompressorToggle = engine::enableCompressorA,
                onReverbToggle = engine::enableReverbA,
                onFlangerToggle = engine::enableFlangerA,
                onFilterToggle = engine::enableFilterA,
            )
            Deck(
                modifier = Modifier.weight(1f),
                initialRate = engine.getPlaybackRateB(),
                volume = volumeB,
                onRateChange = engine::setPlaybackRateB,
                onVolumeChange = { volumeB = it; engine.setVolumeB(it) },
                onCompressorToggle = engine::enableCompressorB,
                onReverbToggle = engine::enableReverbB,
                onFlangerToggle = engine::enableFlangerB,
                onFilterToggle = engine::enableFilterB,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(2f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Slider(
                value = crossfader,
                onValueChange = {
                    crossfader = it
                    engine.setCrossfader(it, volumeA, volumeB)
                },
                valueRange = 0f..1f,
                modifier = Modifier.width(400.dp),
            )
            Button(
                onClick = {
                    if (isPlaying) engine.pausePlayback() else engine.startPlayback()
                    isPlaying = !isPlaying
                },
                modifier = Modifier.width(400.dp),
            ) {
                Text(text = if (isPlaying) "Pause" else "Play")
            }
        }
    }
}

@Composable
private fun Deck(
    initialRate: Float,
    volume: Float,
    onRateChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onCompressorToggle: (Boolean) -> Unit,
    onReverbToggle: (Boolean) -> Unit,
    onFlangerToggle: (Boolean) -> Unit,
    onFilterToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var rate by remember { mutableStateOf(initialRate) }
    var compressor by remember { mutableStateOf(false) }
    var reverb by remember { mutableStateOf(false) }
    var flanger by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.SpaceBetween) {
        LabeledSlider(
            label = "Rate",
            value = rate,
            valueRange = 0f..5f,
            onValueChange = { rate = it; onRateChange(it) },
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                EffectSwitch("Compressor", compressor, Modifier.weight(1f)) { compressor = it; onCompressorToggle(it) }
                EffectSwitch("Reverb", reverb, Modifier.weight(1f)) { reverb = it; onReverbToggle(it) }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                EffectSwitch("Flanger", flanger, Modifier.weight(1f)) { flanger = it; onFlangerToggle(it) }
                EffectSwitch("Filter", filter, Modifier.weight(1f)) { filter = it; onFilterToggle(it) }
            }
        }

        LabeledSlider(
            label = "Vol",
            value = volume,
            valueRange = 0f..1f,
            onValueChange = onVolumeChange,
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = label)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
        )
    }
}

@Composable
private fun EffectSwitch(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = modifier.padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
