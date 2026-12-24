<div align="center">

<img src="docs/assets/hero.svg" alt="Commit Pulse" width="100%" />

<br/>

# Commit Pulse

**2×1 Android widget with a GitHub activity heatmap · Widżet 2×1 na Androida z heatmapą aktywności GitHub**

[🇬🇧 English](README.md) · 🇵🇱 Polski

[![CI](https://github.com/pi0trdotsys/Commit-Pulse/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Commit-Pulse/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/pi0trdotsys/Commit-Pulse)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)](android)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Glance-4285F4?logo=jetpackcompose&logoColor=white)](android)
[![TanStack Start](https://img.shields.io/badge/TanStack%20Start-React-EB4432?logo=react&logoColor=white)](src)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](android)

</div>

## O projekcie

**Commit Pulse** to widget 2×1 na ekran główny Androida, który pokazuje Twoją
codzienną aktywność programistyczną na GitHubie - dokładnie tak, jak
kontribution graph na GitHubie, ale zawsze na wyciągnięcie kciuka, bez
odpalania przeglądarki.

Repozytorium zawiera dwie realizacje tego samego pomysłu:

- **web makieta** (`src/`) - interaktywny prototyp w TanStack Start + React,
  służący do projektowania wyglądu widgetu i aplikacji konfiguracyjnej na
  fikcyjnych danych,
- **natywna aplikacja Android** (`android/`) - pełnoprawny port w Kotlinie:
  prawdziwy widget (Jetpack Glance) zasilany realnymi danymi z GitHub GraphQL
  API, plus aplikacja konfiguracyjna w Jetpack Compose.

Design zbudowany wokół jednego pytania: *jak zmieścić rytm swojej pracy w
2×1 kafelku, nie tracąc przy tym czytelności?* Stąd pięć trybów wizualizacji,
paleta kolorów oparta o oklch i typografia z naciskiem na duże, wyraziste
liczby.

## Zrzuty ekranu

#### Widget - 5 trybów wizualizacji

<img src="docs/assets/widget-modes.svg" alt="Tryby widgetu: heatmapa, sparkline, licznik, pierścień celu, heatmapa 30 dni" width="100%" />

#### Aplikacja konfiguracyjna

<img src="docs/assets/app-screens.svg" alt="Cztery ekrany aplikacji: podgląd, personalizacja, powiadomienia, konto" width="100%" />

> Zrzuty ekranu są wektorowymi (SVG) rekonstrukcjami rzeczywistego UI -
> zbudowanymi z tych samych tokenów kolorów co produkcyjny kod, żeby README
> renderowało się ostro na każdym ekranie i w każdym motywie.

## Funkcje

| | |
|---|---|
| 🔥 **Heatmapa + streak** | Do 52 tygodni aktywności (tyle, ile się zmieści, albo stała liczba), licznik dnia, seria z rogu w stylu GitHuba |
| 📈 **Sparkline** | Krzywa trendu ostatnich dni zamiast siatki kwadratów |
| 🔢 **Licznik** | Duża liczba + delta tydzień do tygodnia |
| 🎯 **Pierścień celu** | Wizualny postęp do dziennego celu commitów |
| 🗓️ **Heatmapa 30 dni** | Kompaktowy widok całego miesiąca rytmu pracy |
| 🎨 **Kolory** | GitHub green, mono, własny kolor HEX albo kolory Material You z tapety (Android 12+) |
| 📐 **Dwa widgety** | Widget 2×1 i pionowy 1×2, oba ze zmienianym rozmiarem |
| 🔐 **Prawdziwe dane** | GitHub GraphQL (`contributionsCollection`), token szyfrowany w Android Keystore |
| 🔔 **Powiadomienia** | Cotygodniowe podsumowanie, alert zagrożonej serii, alert osiągniętego celu |
| ⬇️ **Aktualizacje w aplikacji** | Wypisuje wszystkie zmiany od zainstalowanej wersji, potem pobiera nową, sprawdza ją i instaluje ([`CHANGELOG.md`](CHANGELOG.md)) |
| ⏱️ **Auto-odświeżanie** | WorkManager w tle - co 15 min / 1 godz. / 6 godz. |

## Technologie

**Android (`android/`)**
Kotlin · Jetpack Compose (Material 3) · Jetpack Glance (App Widgets) ·
DataStore · WorkManager · Retrofit + kotlinx.serialization · GitHub GraphQL API ·
androidx.security-crypto

**Web makieta (`src/`)**
TanStack Start · React · TypeScript · Tailwind CSS · shadcn/ui

## Jak zacząć

Pobierz APK z sekcji [Releases](https://github.com/pi0trdotsys/Commit-Pulse/releases/latest) albo uruchom ze źródeł.

### Web makieta

```sh
npm install
npm run dev
```

### Aplikacja Android

```sh
cd android
./gradlew assembleDebug
```

APK trafia do `android/app/build/outputs/apk/debug/app-debug.apk`. Do
zalogowania w zakładce **Konto** potrzebny jest GitHub Personal Access Token
(classic) ze scope `read:user` - token jest szyfrowany lokalnie i nigdy nie
opuszcza urządzenia poza wywołaniami do `api.github.com`.

## Status projektu

Aktywny.

## Licencja

MIT - zobacz [LICENSE](LICENSE).

## Architektura

<img src="docs/assets/architecture.svg" alt="Przepływ danych: GitHub GraphQL → repozytoria Kotlin → widget Glance i aplikacja Compose" width="100%" />

## Struktura repozytorium

```text
.
├── src/                  # web makieta (TanStack Start + React)
│   ├── components/widget/ # WidgetPreview, PhoneFrame, NotificationMock
│   └── lib/               # generator danych, tokeny ustawień
├── android/              # natywna aplikacja Kotlin
│   └── app/src/main/kotlin/com/commitpulse/app/
│       ├── widget/        # Glance AppWidget (5 trybów)
│       ├── github/        # klient GraphQL + bezpieczne przechowywanie tokenu
│       ├── settings/      # DataStore z ustawieniami widgetu
│       ├── work/          # WorkManager: odświeżanie i powiadomienia
│       └── ui/            # ekrany Compose (podgląd, personalizacja, powiadomienia, konto)
└── docs/assets/          # ilustracje SVG użyte w tym README
```

## Znane ograniczenia

- GitHub GraphQL zwraca łączną liczbę kontrybucji (commity + PR-y + review'y +
  issues) w rozbiciu dziennym - bez podziału per typ, stąd przełączniki
  „Pull requesty” / „Review'y” w zakładce Konto są na razie tylko wizualne.
- Logowanie działa przez Personal Access Token; przycisk OAuth z makiety nie
  jest podłączony (wymagałby własnego backendu do wymiany client secret).
- Ustawienia widgetu są globalne dla całej aplikacji - nie ma osobnej
  konfiguracji per instancja widgetu, zgodnie z pierwotną makietą.

---

<div align="center">
<sub>Zbudowane z myślą o tych, którzy wolą zerknąć na ekran główny niż otwierać kolejną kartę przeglądarki.</sub>
</div>
