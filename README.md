# CvSHealth

A simple health tracking app for Android: medications, measurements, reminders and reports.

By **Ulaş Çavuşoğlu** ([@ulas2205](https://github.com/ulas2205))

## Features

- **Medications:** name, dose, optional stock (min/max/current) and intake times.
- **Measurements:** glucose (fasting / after meal), blood pressure (systolic/diastolic), water (glass = 200 mL), weight.
- **Reminders:** medication alarms with full-screen alert and actions (Taken / Snooze / Skip / Ignore). Measurement reminders (water, weight, glucose, blood pressure).
- **Reports:** export PDF or Excel for the last 7 / 30 days.
- **Widget:** upcoming intakes.

## Notes

- This app is for personal record keeping and reminders only. It does not provide medical diagnosis or treatment advice.
- Data is stored locally on the phone (Room/SQLite). No internet permission, no account, no cloud sync.
- Units: water is entered in glasses (1 glass = 200 mL).

## Build

```bash
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk` (minSdk 26, target/compile 36, AGP 8.7.3, Kotlin 2.0.21, Room 2.6.1).

## Support

If this app is useful to you, you can buy me a coffee:

<p><img src="https://raw.githubusercontent.com/ulas2205/Simple-Crypto/main/assets/bitcoin-512.png" width="48" alt="Bitcoin logo"> <b>Bitcoin (BTC):</b></p>

```
bc1qwldk2dzlvxc6xqyvtxqz6ade90srvlxkvxfazs
```

**IBAN (bank transfer):**

```
TR22 0003 2000 0000 0090 2780 07
Ulaş Çavuşoğlu
```

## License

GNU General Public License v3.0. See [LICENSE](LICENSE).
