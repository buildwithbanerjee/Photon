# PHOTON

**Programmable optical signalling for Android.**

PHOTON is a free, offline-first Android flashlight signalling app.

## Modes

- **SOS:** Repeating international Morse distress signal (... --- ...).
- **Strobe:** Adjustable repeating flashlight pulses from 2 to 8 Hz.

## Safety controls

- A prominent in-app STOP control and a STOP action in the persistent notification.
- Every signal session automatically stops after 3 minutes.
- Strobe speed is limited to 2–8 Hz. Rapid flashing can trigger seizures or other adverse reactions in photosensitive people.
- Do not point the light at anyone's eyes, drivers, or aircraft. SOS is for genuine emergencies.

## Requirements

- Android 10 (API 29) or newer.
- A device with a camera LED flash.
- Camera permission, required by Android to control the torch.

## Build

Run `gradle assembleDebug`. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds and tests the app on pushes and pull requests to `main`. Download the APK from the workflow run's Artifacts section.

## Privacy

PHOTON does not need an account, internet access, analytics, or a backend. Signal generation happens on-device.

## License

MIT. See [LICENSE](LICENSE).
