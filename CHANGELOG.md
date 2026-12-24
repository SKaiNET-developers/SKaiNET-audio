# Changelog

All notable changes to SKaiNET-audio are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.3.2] - 2026-12-24

Built against SKaiNET core 0.70.0. No change in this library's own code.

### Changed

- **Built against SKaiNET core 0.70.0** (was 0.69.0)
  ([#40](https://github.com/SKaiNET-developers/SKaiNET-audio/issues/40)). Core 0.70.0 renames the execution
  contexts and takes the operations off the tensor. The sources of this library needed no change, and its public
  API is the same. One test uses `DataTensor` where it used `VoidOpsTensor`. Code of your own that computes with
  tensors follows the migration tables in the core changelog for 0.70.0.

## [0.3.1] - 2026-12-23

Built against SKaiNET core 0.69.0. No change in this library's own code.

### Changed

- **Built against SKaiNET core 0.69.0** (was 0.68.0). No source change was needed.

## [0.3.0] - 2026-12-22

### Added

- **`audio-media`: `Audio` and `ChannelLayout`, moved from the SKaiNET engine**
  ([SKaiNET #1748](https://github.com/SKaiNET-developers/SKaiNET/issues/1748)). `Audio<T, V>` is a
  SKaiNET tensor together with its sample rate and channel layout. The classes come from the
  engine module `skainet-data-media` (engine `develop` at `96f6244b`) with their history. The
  package changes from `sk.ainet.data.media` to `sk.ainet.audio.media`, so that they can be used
  next to engine 0.68.0, which still contains the old ones; class and function names are
  unchanged. `audio-media` is the only module that depends on the engine
  (`sk.ainet.core:skainet-lang-core:0.68.0`); the other modules stay free of it.

## [0.2.2] - 2026-10-21

### Changed

- **`audio-mel`: `MelSpectrogram` uses an FFT instead of the direct DFT** — a mixed-radix FFT
  (radix 4, 2 and 5 butterflies in closed form, 3 and larger factors generically), so Whisper's
  400-point frame (4·4·5·5) needs no power-of-two size. Each mel filter is summed over its non-zero
  band only. A 4 s Whisper window takes 5.8 ms instead of 38 ms on the JVM, and on an arm32
  Android device the log-mel drops from ≈ 0.88 s to ≈ 0.2 s; the 640 KB cos/sin tables are gone.
  Output against the `whisper.log_mel_spectrogram` golden: cosine 0.99999999 (was 0.99999998).
  `MelSpectrogram` stays safe to share across threads (the FFT's buffers are per call).
- CI: `android-actions/setup-android` 4.0.1 → 4.0.4 — 4.0.1 no longer installs the SDK on the
  macOS 26 runner image (`sdkmanager`: "Failed to find package 'tools'"), which failed both the POM
  check and the publish workflow.

## [0.2.1] - 2026-09-13

### Changed

- Bumped `sk.ainet.multiplatform`/`sk.ainet.npm-pins` from `1.0.0` to `1.1.0` — picks up the
  new centralized `jvmTarget` default (`JvmTarget.JVM_17` for the plain `jvm()` target),
  previously left unset and implicitly following whatever JDK ran the build. No source changes
  needed; verified via `javap` that compiled class files now carry major version 61 (Java 17)
  regardless of host JDK.

## [0.2.0] - 2026-09-12

### Added

- `linuxX64` target across all six modules (alongside the existing `linuxArm64`).
- `.github/dependabot.yml` — automated `gradle` and `github-actions` dependency-CVE scanning
  (there was none before this release).

### Changed

- All six modules now adopt `sk.ainet.multiplatform`/`sk.ainet.npm-pins` from
  [SKaiNET-build-logic](https://github.com/SKaiNET-developers/SKaiNET-build-logic) instead of
  hand-rolled per-module target lists and `android {}` blocks — no functional change, but the
  `linuxX64` gap above is now structurally impossible to reintroduce (the shared `linux` target
  group always adds `linuxX64` and `linuxArm64` together).

## [0.1.0] - 2026-09-11

First public release. Pure Kotlin Multiplatform audio preprocessing and streaming
utilities for the SKaiNET ASR family, with no dependency on the SKaiNET engine.
Generalized from the audio and stream modules of the SKaiNET Whisper project.

### Added

- **`audio-core`** — neutral value types (`Pcm`, `FeatureFrames`, `FeatureExtractor`) and a
  linear `Resampler` to 16 kHz mono.
- **`audio-wav`** — `Wav`, a single RIFF/WAV codec: 16-bit PCM decode with any channel count
  downmixed to mono, mono encode, pure Kotlin over `ByteArray`.
- **`audio-mel`** — `MelSpectrogram(filterbank, MelConfig)`, a parameterized log-mel front end.
  `MelConfig.whisper()` (80 mel, verified against `whisper.log_mel_spectrogram`, cosine ≈ 1.0)
  and `MelConfig.parakeet()` (128 mel, natural length). `MelFilterbanks.slaney(...)` generates
  Slaney-normalized triangular filterbanks.
- **`audio-source`** — the `AudioSource` Flow abstraction with `WavAudioSource` (JVM) and
  `MicAudioSource` (Android `AudioRecord`).
- **`audio-stream`** — `windows(...)`, chunk-boundary-independent window buffering with
  terminal-window marking.
- **`audio-vad`** — `VoiceActivityDetector` with a default `EnergyVad`, and `Endpointer`,
  which turns per-frame speech decisions into line events (`LineOpened` / `Pcm` / `LineClosed`).
- Targets: `jvm`, `android`, `androidNativeArm32`, `androidNativeArm64`, `iosArm64`,
  `macosArm64`, `linuxArm64`, `js`, `wasmJs` (the `audio-source` and `audio-stream` modules
  omit `js`).
- Maven Central publishing under `sk.ainet.audio:audio-*`, mirroring the SKaiNET engine
  repository's release workflow.

[Unreleased]: https://github.com/SKaiNET-developers/SKaiNET-audio/compare/0.3.2...HEAD
[0.3.2]: https://github.com/SKaiNET-developers/SKaiNET-audio/compare/0.3.1...0.3.2
[0.3.1]: https://github.com/SKaiNET-developers/SKaiNET-audio/compare/0.3.0...0.3.1
[0.3.0]: https://github.com/SKaiNET-developers/SKaiNET-audio/compare/0.2.2...0.3.0
[0.2.2]: https://github.com/SKaiNET-developers/SKaiNET-audio/compare/0.2.1...0.2.2
[0.2.1]: https://github.com/SKaiNET-developers/SKaiNET-audio/compare/0.2.0...0.2.1
[0.2.0]: https://github.com/SKaiNET-developers/SKaiNET-audio/compare/0.1.0...0.2.0
[0.1.0]: https://github.com/SKaiNET-developers/SKaiNET-audio/releases/tag/0.1.0
