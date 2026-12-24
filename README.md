<div align="center">

<img src="docs/screenshots/en/widget-large.png" width="560" alt="The Commit Pulse widget: green squares of the last weeks, today's count and the streak">

# Commit Pulse

**Android widget with your GitHub contribution graph, for a glance at the home screen instead of another browser tab.**

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

[![CI](https://github.com/pi0trdotsys/Commit-Pulse/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Commit-Pulse/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/pi0trdotsys/Commit-Pulse)](https://github.com/pi0trdotsys/Commit-Pulse/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![License](https://img.shields.io/github/license/pi0trdotsys/Commit-Pulse)](LICENSE)

[**Download**](https://github.com/pi0trdotsys/Commit-Pulse/releases/latest) · [Changelog](CHANGELOG.md) · [Report a problem](https://github.com/pi0trdotsys/Commit-Pulse/issues)

</div>

How do you fit the rhythm of your work into a tile two cells wide and one cell high, and still be able to read it? Commit Pulse has five answers, from the green squares you know from GitHub to one big number. The widget reads your real contributions from GitHub, and an app sets how it looks and when it reminds you about a streak. The app is in English and Polish.

The repository holds the native Android app in [`android/`](android) and, in [`src/`](src), the web mockup with made-up data in which its look was designed.

## Screenshots

The five modes of the 2×1 widget on the home screen:

| Heatmap + number | Sparkline | Counter |
|---|---|---|
| <img src="docs/screenshots/en/widget-heatmap.png" width="240" alt="Green squares of the last weeks, 7 contributions today, 21 more than in the previous 7 days, a 23-day streak"> | <img src="docs/screenshots/en/widget-line.png" width="240" alt="A line of the last 14 days with the number for today"> | <img src="docs/screenshots/en/widget-counter.png" width="240" alt="A big number 7 and the change from the previous 7 days"> |

| Goal ring | 30-day heatmap |
|---|---|
| <img src="docs/screenshots/en/widget-goal.png" width="240" alt="A ring filled in seven eighths of the daily goal, with the streak next to it"> | <img src="docs/screenshots/en/widget-30-days.png" width="240" alt="Green squares of the last 30 days"> |

The app, where you choose the look:

| Preview | Customise | Dark mode |
|---|---|---|
| <img src="docs/screenshots/en/preview.png" width="250" alt="Preview tab: the widget in three sizes and the list of modes"> | <img src="docs/screenshots/en/customise.png" width="250" alt="Customise tab: minimal style, Material You and the palette"> | <img src="docs/screenshots/en/preview-dark.png" width="250" alt="Preview tab in dark mode"> |

The weekly summary:

<img src="docs/screenshots/en/notification.png" width="480" alt="Notification: Last week 54 contributions, 5 more than the week before">

The contributions are made up.

## Features

- **Contribution graph like on GitHub.** Up to 52 weeks, as many as fit or a fixed number, with today's count, the streak and the change from the previous 7 days.
- **Five modes.** Heatmap with a number, a line chart of 7, 14 or 30 days, one big number, a ring that fills up to your daily goal, and a heatmap of the last 30 days.
- **Two widgets in any size.** A horizontal 2×1 and a vertical 1×2. Both can be resized, and the horizontal one goes down to a single cell.
- **Your colours.** GitHub green, mono, any colour given in HEX, or colours from the wallpaper (Material You, Android 12 and newer). The background can be transparent, and the minimal style hides all labels.
- **Numbers you can check.** The card **Where do these numbers come from?** lists the dates behind each of them. The trend is a difference or a percentage, as you choose.
- **Notifications.** A summary of the week on the day and at the time you set, a warning at 20:00 when a streak is about to break, the daily goal reached, a record day, and streaks such as 7 or 30 days.
- **Refresh in the background.** Every 15 minutes, every hour or every 6 hours. A tap on the widget opens the app or your GitHub profile, or refreshes the data.
- **English and Polish.** The app, the widget and the notifications follow the language of the phone, or the one you choose in the **Account** tab.
- **Updates from inside the app.** With the full list of changes, including those of skipped versions.

## Getting started

### Install

1. On a phone with Android 8 or newer, download the APK from the [latest release](https://github.com/pi0trdotsys/Commit-Pulse/releases/latest) and open it. The first time, Android asks you to allow installing it.
2. On GitHub, create a [personal access token (classic)](https://github.com/settings/tokens/new?scopes=read:user&description=Commit%20Pulse) with only the `read:user` scope.
3. In the app open the **Account** tab, paste the token and tap **Connect to GitHub**.
4. Add the Commit Pulse widget to the home screen. Choose its mode in the **Preview** tab, and the colours, goal and refreshing in **Customise**.

### Update

When you open the app, at most every 6 hours, it looks for a new version and shows what has changed since the one you have. About once a day it also checks in the background, even if you never open it, and sends one notification per version, with the list of changes and an **Update** button. A switch in the **Updates** section turns the notifications off. Tap **Update** and, if Android asks, confirm; your data stays. You can also check by hand in the **Account** tab.

This works from version 1.4.0 on. Install the newest APK over an older version once; the settings stay. Only versions 1.0 and 1.1 have to be uninstalled first, because they have a different signature.

### Build from source

You need JDK 17 or newer and the Android SDK (platform 36).

```bash
git clone https://github.com/pi0trdotsys/Commit-Pulse.git
cd Commit-Pulse/android
./gradlew assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/`.

## How it works

![Diagram: GitHub GraphQL sends data to the Kotlin app, which feeds the widget and the settings app; the web mockup is the source of the design](docs/assets/architecture.svg)

The app asks the GitHub GraphQL API for your contribution calendar of the last year, saves it on the phone and draws the widget from it.

- **Contributions** are commits, pull requests, issues and reviews together, just like the green squares on your profile. Private repositories count only if you have turned on private contributions in your GitHub profile.
- **Trend** is the sum of the last 7 days, including today, minus the sum of the 7 days before. The window moves every day, so it does not start from zero on Monday.
- **Streak** is the number of days in a row with at least one contribution. An empty today does not break it until the day is over.
- **Colour of a square** depends on the busiest day you can see in the graph.

## Privacy

- There is no server of the project, no ads and no analytics. The app talks only to GitHub.
- The token is encrypted with a key from the Android Keystore and is sent only to `api.github.com`. Signing out removes it from the phone.
- From GitHub the app reads your login, the address of your profile picture and the number of contributions on each day. It does not read code or names of repositories.
- The settings and the downloaded numbers stay on the phone. Android's own backup may include them.
- When you open the app, it also asks GitHub about new versions, and it downloads one when you agree. Like every website, GitHub sees your IP address.

## Tech stack

- **App:** Kotlin, Jetpack Compose with Material 3, Glance for the widget, WorkManager for refreshing and notifications.
- **Data:** GitHub GraphQL API through Retrofit and kotlinx.serialization, DataStore for settings, AndroidX Security Crypto for the token.
- **Web mockup:** TypeScript, React, TanStack Start, Tailwind CSS, shadcn/ui.

## Development

The same checks run in CI:

```bash
cd android && ./gradlew testDebugUnitTest assembleDebug   # app
bun install && bun run lint && bun run test && bun run build   # mockup, in the main folder
```

`bun run dev` starts the mockup in a browser.

| Path | What is inside |
|---|---|
| `android/app/src/main/kotlin/com/commitpulse/app/widget/` | Both widgets and their five modes |
| `…/data/` | Statistics and widget layout, without Android code |
| `…/github/` | GraphQL client and token storage |
| `…/settings/` | Settings of the widget (DataStore) |
| `…/work/` | Refreshing and notifications (WorkManager) |
| `…/ui/` | Screens of the app: preview, customise, notifications, account |
| `…/update/` | Updates from inside the app |
| `src/` | Web mockup: widget, phone frame, notification and a generator of made-up data |
| `docs/screenshots/` | Pictures used in the READMEs, in English (`en`) and in Polish (`pl`) |
| `docs/assets/` | The diagram of how the app works, in both languages |

## Project status

Active. Known limits:

- GitHub gives one number for each day, without a split into commits, pull requests and reviews. The switches under **Activity sources** in the **Account** tab do not change anything yet.
- You sign in only with a token. Signing in with a GitHub button would need a server of its own.
- All widgets share the same settings.

## License

[MIT](LICENSE).
