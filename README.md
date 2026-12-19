<p align="center">
  <img src="assets/icon.svg" alt="Nodoze icon" width="112" height="112">
</p>

<h1 align="center">Nodoze</h1>

<p align="center">
  A minimal Android Quick Settings tile that keeps your screen on.<br>
  No options, no permission prompts, and it turns off automatically when you lock your phone.
</p>

<p align="center">
  <img src="assets/screenshot-setup.png" alt="Setup screen" width="28%">
  &nbsp;
  <img src="assets/screenshot-active.png" alt="Active toggle in dark mode" width="28%">
  &nbsp;
  <img src="assets/screenshot-tile.png" alt="Quick Settings tile" width="28%">
</p>

## Features

- Quick Settings tile and in-app Material 3 toggle that stay in sync
- Turns off automatically when the screen locks
- Dynamic wallpaper colors (Material You) in light and dark mode
- No runtime permissions, no internet access

## Requirements

Android 13 or newer.

## Install

Download the latest APK from [Releases](https://github.com/sobakintech/nodoze/releases), or track releases automatically with [Obtainium](https://github.com/ImranR98/Obtainium).

If your phone aggressively kills background apps and stops Nodoze early, open the info sheet in the app and set battery usage to **Unrestricted**.

## Build

```sh
./gradlew :app:assembleRelease
```

To sign a release build locally, add a gitignored `keystore.properties` in the project root:

```properties
storeFile=nodoze-release.jks
storePassword=...
keyAlias=nodoze
keyPassword=...
```

You can also pass `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` as environment variables.

## License

[GNU General Public License v3.0](LICENSE)
