# PHOTON

**Programmable optical signalling for Android.**

PHOTON is a free, offline-first Android flashlight signalling app. Version 0.1.0 focuses on two modes:

- **SOS:** Repeating international Morse distress signal (... --- ...).
- **Strobe:** Rapid, repeating flashlight pulses at 5 Hz.

## Requirements

- Android 10 (API 29) or newer.
- A device with a camera LED flash.
- Camera permission, required by Android to control the torch.

## Build

Run `gradle assembleDebug`. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds and tests the app on pushes and pull requests to `main`. Download the APK from the workflow run's Artifacts section.

## Safety

Rapid flashing can trigger seizures or other adverse reactions in photosensitive people. Do not point the light at anyone's eyes, drivers, or aircraft. Use SOS only when appropriate.

## Privacy

PHOTON does not need an account, internet access, analytics, or a backend. Signal generation happens on-device.

## License

MIT. See [LICENSE](LICENSE).
