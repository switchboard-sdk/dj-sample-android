# DJ App - Android

## Important Links

<a href="https://docs.switchboard.audio/docs/examples/dj-app/" target="_blank">Find more info on the DJ App HERE</a>

<a href="https://docs.switchboard.audio/" target="_blank">Find more info on the Switchboard SDK HERE</a>

 <a href="https://youtu.be/KG9dhcbjchE" target="_blank">YouTube Demo Video</a> 

## Setup

No manual setup step is required. The SwitchboardSDK and its Superpowered extension are declared as Gradle dependencies (see `gradle/libs.versions.toml`) and resolved automatically from Maven when you build. Just open the project in Android Studio, or run:

```
./gradlew assembleDebug
```

The app targets **SwitchboardSDK 3.2.4** and is built with **Jetpack Compose** for the UI and the **v3 JSON audio-graph API** for the audio engine.

## About the DJ App

*DJ apps are really popular in the audio app ecosystem, giving both amateur and professional DJs the tools to mix, scratch, and blend music right from their mobile devices. Creating the perfect mix is an art form, and developing an app to support that art is no less challenging.*

*The conceptual foundation of a DJ app may seem simple, but the actual execution can get complicated, especially when dealing with real-time audio manipulation and synchronization. Elements like beat-matching, crossfading, must be flawlessly integrated to ensure a seamless user experience.*

*Enter SwitchboardSDK. Utilizing this framework significantly eases the development hurdles of building a DJ app. This SDK allows you to tie together different audio nodes, to create a robust, real-time audio manipulation platform. This example aims to demonstrate how you can efficiently construct a high-quality DJ app leveraging the capabilities of SwitchboardSDK.*

## Features

The app has the following **features**:

- Mixing tracks
- Applying various effects
- Beat and tempo sync

### Main Screen

The main screen features volume and effect controls for both tracks, as well as a crossfader that allows for smooth transitions between the tracks.

<img src="./img/dj-app-main-screen.png" width="640" />

#### Audio Graph

The audio graph is described declaratively as JSON and created via `Switchboard.createEngine`. Each deck is a chain of Superpowered nodes, and both decks are summed by a single `Mixer` into the output node. It has the following structure (node id: node type):

```mermaid
flowchart LR
idPlayerA["playerA: Superpowered.AdvancedAudioPlayer"]-->idGainA["gainA: Gain"]
idGainA-->idCompressorA["compressorA: Superpowered.Compressor"]
idCompressorA-->idFlangerA["flangerA: Superpowered.Flanger"]
idFlangerA-->idReverbA["reverbA: Superpowered.Reverb"]
idReverbA-->idFilterA["filterA: Superpowered.Filter"]
idFilterA-->idMixer["mixer: Mixer"]

idPlayerB["playerB: Superpowered.AdvancedAudioPlayer"]-->idGainB["gainB: Gain"]
idGainB-->idCompressorB["compressorB: Superpowered.Compressor"]
idCompressorB-->idFlangerB["flangerB: Superpowered.Flanger"]
idFlangerB-->idReverbB["reverbB: Superpowered.Reverb"]
idReverbB-->idFilterB["filterB: Superpowered.Filter"]
idFilterB-->idMixer

idMixer-->idOutput(outputNode)
```

## Important Links

<a href="https://docs.switchboard.audio/docs/examples/dj-app/" target="_blank">Find more info on the DJ App HERE</a>

<a href="https://docs.switchboard.audio/" target="_blank">Find more info on the Switchboard SDK HERE</a>

