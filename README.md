<div align="center">

<img src="docs/assets/hero.svg" alt="Commit Pulse" width="100%" />

<br/>

# Commit Pulse

**2×1 Android widget with a GitHub activity heatmap · Widżet 2×1 na Androida z heatmapą aktywności GitHub**

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

[![CI](https://github.com/pi0trdotsys/Commit-Pulse/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Commit-Pulse/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/pi0trdotsys/Commit-Pulse)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)](android)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Glance-4285F4?logo=jetpackcompose&logoColor=white)](android)
[![TanStack Start](https://img.shields.io/badge/TanStack%20Start-React-EB4432?logo=react&logoColor=white)](src)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](android)

</div>

## About

**Commit Pulse** is a 2×1 Android home-screen widget that shows your daily coding activity on GitHub - exactly like GitHub's contribution graph, but always within thumb's reach, without opening a browser.

The repository contains two implementations of the same idea:

- **web mockup** (`src/`) - an interactive prototype in TanStack Start + React, used to design the look of the widget and the settings app on fictional data,
- **native Android app** (`android/`) - a full port in Kotlin: a real widget (Jetpack Glance) fed with real data from the GitHub GraphQL API, plus a settings app in Jetpack Compose.

The design is built around one question: *how do you fit the rhythm of your work into a 2×1 tile without losing legibility?* Hence five visualisation modes, a colour palette based on oklch and typography that favours large, expressive numbers.

## Screenshots

#### Widget - 5 visualisation modes

<img src="docs/assets/widget-modes.svg" alt="Widget modes: heatmap, sparkline, counter, goal ring, 30-day heatmap" width="100%" />

#### Settings app

<img src="docs/assets/app-screens.svg" alt="Four app screens: preview, personalisation, notifications, account" width="100%" />

> The screenshots are vector (SVG) reconstructions of the real UI - built from the same colour tokens as the production code, so the README renders sharply on every screen and in every theme.

## Features

| | |
|---|---|
| 🔥 **Heatmap + streak** | Up to 52 weeks of activity (as many as fit, or a fixed number), a day counter, a GitHub-style streak corner |
| 📈 **Sparkline** | A trend curve of the last few days instead of a grid of squares |
| 🔢 **Counter** | A big number + week-over-week delta |
| 🎯 **Goal ring** | Visual progress towards the daily commit goal |
| 🗓️ **30-day heatmap** | A compact view of the whole month's rhythm |
| 🎨 **Colours** | GitHub green, mono, your own HEX colour, or Material You colours from the wallpaper (Android 12+) |
| 📐 **Two widgets** | A 2×1 widget and a vertical 1×2 one, both resizable |
| 🔐 **Real data** | GitHub GraphQL (`contributionsCollection`), token encrypted in the Android Keystore |
| 🔔 **Notifications** | Weekly summary, streak-at-risk alert, goal-reached alert |
| ⬇️ **In-app updates** | Lists every change since the installed version, then downloads, verifies and installs the new one ([`CHANGELOG.md`](CHANGELOG.md)) |
| ⏱️ **Auto-refresh** | WorkManager in the background - every 15 min / 1 h / 6 h |

## Tech stack

**Android (`android/`)**
Kotlin · Jetpack Compose (Material 3) · Jetpack Glance (App Widgets) ·
DataStore · WorkManager · Retrofit + kotlinx.serialization · GitHub GraphQL API ·
androidx.security-crypto

**Web mockup (`src/`)**
TanStack Start · React · TypeScript · Tailwind CSS · shadcn/ui

## Getting started

Download the APK from [Releases](https://github.com/pi0trdotsys/Commit-Pulse/releases/latest), or run it from source.

### Web mockup

```sh
npm install
npm run dev
```

### Android app

```sh
cd android
./gradlew assembleDebug
```

The APK ends up in `android/app/build/outputs/apk/debug/app-debug.apk`. To sign in on the **Account** tab you need a GitHub Personal Access Token (classic) with the `read:user` scope - the token is encrypted locally and never leaves the device except in calls to `api.github.com`.

## Project status

Active.

## License

MIT - see [LICENSE](LICENSE).

## Architecture

<img src="docs/assets/architecture.svg" alt="Data flow: GitHub GraphQL → Kotlin repositories → Glance widget and Compose app" width="100%" />

## Repository structure

```text
.
├── src/                  # web mockup (TanStack Start + React)
│   ├── components/widget/ # WidgetPreview, PhoneFrame, NotificationMock
│   └── lib/               # data generator, settings tokens
├── android/              # native Kotlin app
│   └── app/src/main/kotlin/com/commitpulse/app/
│       ├── widget/        # Glance AppWidget (5 modes)
│       ├── github/        # GraphQL client + secure token storage
│       ├── settings/      # DataStore with widget settings
│       ├── work/          # WorkManager: refresh and notifications
│       └── ui/            # Compose screens (preview, personalisation, notifications, account)
└── docs/assets/          # SVG illustrations used in this README
```

## Known limitations

- GitHub GraphQL returns the total number of contributions (commits + PRs + reviews + issues) broken down by day - with no split per type, so the "Pull requests" / "Reviews" switches on the Account tab are visual only for now.
- Sign-in works through a Personal Access Token; the OAuth button from the mockup is not wired up (it would need a backend of its own to exchange the client secret).
- Widget settings are global for the whole app - there is no separate configuration per widget instance, as in the original mockup.

---

<div align="center">
<sub>Built for those who would rather glance at the home screen than open yet another browser tab.</sub>
</div>
