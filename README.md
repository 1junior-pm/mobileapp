# Phone Manager

A **personal, device-owner** Android app that does three things, all locally and transparently:

1. **Call-log viewer** — browse, search, and filter your phone's own call history.
2. **SMS backup / export** — view your own text messages and export them to a CSV you control.
3. **Personal call recorder** — record *your own* calls with an always-visible notification and
   an audible start tone; recordings are stored only on this device.

## What this app deliberately does NOT do

This project was scoped to stay firmly on the right side of the line that separates a personal
tool from stalkerware. It therefore does **not**:

- Request the `INTERNET` permission — nothing can be uploaded off the device.
- Become the default Phone or SMS app, or intercept/modify messages.
- Use AccessibilityService abuse, root taps, or any covert workaround to defeat OS recording limits.
- Hide itself, run without a visible notification, or record without an audible tone.

If you need covert monitoring of someone else's device, this is not that, by design — and building
that is illegal in most jurisdictions.

## Requirements

- Android Studio (Ladybug or newer)
- Android SDK Platform 35, minSdk 28
- JDK 17
- A **physical device** (call state, call log, SMS, and mic recording don't work on an emulator)

## Build & run

```bash
# From Android Studio: Open the PhoneManager folder, let Gradle sync, then Run on a device.
# Or from the CLI once the Gradle wrapper jar is present:
./gradlew :app:assembleDebug
./gradlew :app:installDebug   # with a device connected
```

> The Gradle wrapper `.jar` is not checked in. Android Studio regenerates it on first open, or run
> `gradle wrapper --gradle-version 8.9` if you have Gradle installed locally.

Because `READ_SMS` and `READ_CALL_LOG` are restricted permissions, the debug build installed via
Android Studio works normally; a Play Store release would require special declarations (and this
app is intended for private/sideloaded use, not Play).

## Architecture

MVVM + Repository, Jetpack Compose, single-Activity with bottom navigation.

```
ui/            Compose screens + ViewModels (calllog, sms, recorder, settings, consent, navigation)
data/model     Plain data classes read live from system providers (calls, SMS)
data/db        Room — stores ONLY metadata for recordings the app itself made
data/repository CallLog / SMS / Recording / Contact repositories (read-only against OS providers)
data/prefs     DataStore-backed settings (consent, auto-record, auto-delete)
recorder/      Foreground microphone service + phone-state receiver + shared recorder state
util/          Formatters, permission list, CSV export
```

## Known platform limitations (by design, not bugs)

- **Call audio on Android 9+**: the OS restricts access to the far-end voice stream for non-dialer
  apps. Depending on device and OEM, a recording may capture only your microphone. The app does not
  attempt to circumvent this.
- **Auto-record on Android 14+**: starting a microphone foreground service from a background
  broadcast can be blocked by the OS. When that happens, auto-record no-ops and the in-app manual
  **Record** button remains the reliable path.
- Some OEMs (Samsung, Xiaomi, etc.) block or beep-tone call recording at the firmware level.

## Legal

Call-recording consent laws vary by country and US state; many require all-party consent. Only
record your own line where it is lawful for you to do so. Do not install this on a device you do
not own or without the knowledge of the people using it.
