<div align="center">

<img src="docs/screenshots/pl/widget-large.png" width="560" alt="Widżet Commit Pulse: zielone kwadraty z ostatnich tygodni, dzisiejsza liczba i seria">

# Commit Pulse

**Widżet na Androida z Twoim wykresem aktywności z GitHuba: wystarczy spojrzeć na ekran główny, zamiast otwierać kolejną kartę przeglądarki.**

[🇬🇧 English](README.md) · 🇵🇱 Polski

[![CI](https://github.com/pi0trdotsys/Commit-Pulse/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Commit-Pulse/actions/workflows/ci.yml)
[![Wydanie](https://img.shields.io/github/v/release/pi0trdotsys/Commit-Pulse)](https://github.com/pi0trdotsys/Commit-Pulse/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![Licencja](https://img.shields.io/github/license/pi0trdotsys/Commit-Pulse)](LICENSE)

[**Pobierz**](https://github.com/pi0trdotsys/Commit-Pulse/releases/latest) · [Historia zmian](CHANGELOG.md) · [Zgłoś problem](https://github.com/pi0trdotsys/Commit-Pulse/issues)

</div>

Jak zmieścić rytm swojej pracy w kafelku szerokim na dwa pola i wysokim na jedno, żeby dało się go odczytać? Commit Pulse ma pięć odpowiedzi, od zielonych kwadratów znanych z GitHuba po jedną dużą liczbę. Widżet czyta Twoją prawdziwą aktywność z GitHuba, a w aplikacji ustawiasz, jak wygląda i kiedy przypomina o serii. Aplikacja jest po polsku i po angielsku.

W repozytorium jest natywna aplikacja na Androida w [`android/`](android) i, w [`src/`](src), webowa makieta ze zmyślonymi danymi, w której powstał jej wygląd.

## Zrzuty ekranu

Pięć trybów widżetu 2×1 na ekranie głównym:

| Heatmapa + liczba | Sparkline | Licznik |
|---|---|---|
| <img src="docs/screenshots/pl/widget-heatmap.png" width="240" alt="Zielone kwadraty z ostatnich tygodni, dziś 7 kontrybucji, o 21 więcej niż w poprzednich 7 dniach, seria 23 dni"> | <img src="docs/screenshots/pl/widget-line.png" width="240" alt="Linia z ostatnich 14 dni i dzisiejsza liczba"> | <img src="docs/screenshots/pl/widget-counter.png" width="240" alt="Duża liczba 7 i zmiana względem poprzednich 7 dni"> |

| Pierścień celu | Heatmapa 30 dni |
|---|---|
| <img src="docs/screenshots/pl/widget-goal.png" width="240" alt="Pierścień wypełniony w siedmiu ósmych dziennego celu, obok seria"> | <img src="docs/screenshots/pl/widget-30-days.png" width="240" alt="Zielone kwadraty z ostatnich 30 dni"> |

Aplikacja, w której wybierasz wygląd:

| Podgląd | Personalizacja | Ciemny motyw |
|---|---|---|
| <img src="docs/screenshots/pl/preview.png" width="250" alt="Zakładka Podgląd: widżet w trzech rozmiarach i lista trybów"> | <img src="docs/screenshots/pl/customise.png" width="250" alt="Zakładka Personalizacja: styl minimalistyczny, Material You i paleta"> | <img src="docs/screenshots/pl/preview-dark.png" width="250" alt="Zakładka Podgląd w ciemnym motywie"> |

Podsumowanie tygodnia:

<img src="docs/screenshots/pl/notification.png" width="480" alt="Powiadomienie: miniony tydzień 54 kontrybucje, o 5 więcej niż tydzień wcześniej">

Kontrybucje są zmyślone.

## Funkcje

- **Wykres aktywności jak na GitHubie.** Do 52 tygodni, tyle, ile się zmieści, albo stała liczba, z dzisiejszą liczbą, serią i zmianą względem poprzednich 7 dni.
- **Pięć trybów.** Heatmapa z liczbą, wykres liniowy z 7, 14 lub 30 dni, jedna duża liczba, pierścień, który zapełnia się do dziennego celu, i heatmapa z ostatnich 30 dni.
- **Dwa widżety w dowolnym rozmiarze.** Poziomy 2×1 i pionowy 1×2. W obu można zmieniać rozmiar, a poziomy da się zmniejszyć do jednego pola.
- **Twoje kolory.** Zielony z GitHuba, mono, dowolny kolor zapisany w HEX albo kolory z tapety (Material You, od Androida 12). Tło może być przezroczyste, a styl minimalistyczny ukrywa wszystkie napisy.
- **Liczby, które możesz sprawdzić.** Karta **Skąd te liczby?** wypisuje daty, z których każda wynika. Trend to różnica albo procent, zależnie od wyboru.
- **Powiadomienia.** Podsumowanie tygodnia w wybrany dzień i o wybranej godzinie, ostrzeżenie o 20:00, gdy seria może się urwać, osiągnięty cel dzienny, rekord dnia oraz serie, na przykład 7 lub 30 dni.
- **Odświeżanie w tle.** Co 15 minut, co godzinę albo co 6 godzin. Dotknięcie widżetu otwiera aplikację lub Twój profil na GitHubie albo odświeża dane.
- **Po polsku i po angielsku.** Aplikacja, widżet i powiadomienia mówią językiem telefonu albo tym, który wybierzesz w zakładce **Konto**.
- **Aktualizacje z wnętrza aplikacji.** Z pełną listą zmian, także z pominiętych wersji.

## Jak zacząć

### Instalacja

1. Na telefonie z Androidem 8 lub nowszym pobierz plik APK z [najnowszego wydania](https://github.com/pi0trdotsys/Commit-Pulse/releases/latest) i go otwórz. Za pierwszym razem Android poprosi o zgodę na instalację.
2. Na GitHubie utwórz [token dostępu (Personal access token, classic)](https://github.com/settings/tokens/new?scopes=read:user&description=Commit%20Pulse) z samym zakresem `read:user`.
3. W aplikacji otwórz zakładkę **Konto**, wklej token i dotknij **Połącz z GitHub**.
4. Dodaj widżet Commit Pulse do ekranu głównego. Tryb wybierzesz w zakładce **Podgląd**, a kolory, cel i odświeżanie w zakładce **Personalizacja**.

### Aktualizacja

Po otwarciu, najwyżej co 6 godzin, aplikacja sprawdza, czy jest nowa wersja, i pokazuje, co się zmieniło od tej, którą masz. Raz na dobę sprawdza też w tle, także gdy nikt jej nie otwiera, i wysyła jedno powiadomienie na wersję: z listą zmian i przyciskiem **Zaktualizuj**. Powiadomienia wyłączysz przełącznikiem w sekcji **Aktualizacje**. Dotknij **Zaktualizuj** i potwierdź, jeśli Android zapyta; dane zostają. Możesz też sprawdzić ręcznie w zakładce **Konto**.

Działa to od wersji 1.4.0. Na starszej wersji zainstaluj raz najnowszy plik APK; ustawienia zostaną. Tylko wersje 1.0 i 1.1 trzeba najpierw odinstalować, bo mają inny podpis.

### Budowanie ze źródeł

Potrzebne są JDK 17 lub nowszy i Android SDK (platforma 36).

```bash
git clone https://github.com/pi0trdotsys/Commit-Pulse.git
cd Commit-Pulse/android
./gradlew assembleDebug
```

Plik APK powstaje w `android/app/build/outputs/apk/debug/`.

## Jak to działa

![Schemat: GitHub GraphQL przekazuje dane aplikacji w Kotlinie, a ona widżetowi i ekranom ustawień; webowa makieta to źródło wyglądu](docs/assets/architecture.pl.svg)

Aplikacja pyta GitHub GraphQL API o Twój kalendarz aktywności z ostatniego roku, zapisuje go na telefonie i rysuje z niego widżet.

- **Aktywność** (contributions) to razem commity, pull requesty, zgłoszenia (issues) i review, tak jak zielone kwadraty na Twoim profilu. Prywatne repozytoria liczą się tylko wtedy, gdy na profilu GitHuba włączysz pokazywanie prywatnej aktywności.
- **Trend** to suma z ostatnich 7 dni, razem z dzisiejszym, minus suma z 7 dni wcześniej. Okno przesuwa się codziennie, więc w poniedziałek nie zaczyna od zera.
- **Seria** to liczba dni z rzędu z jakąkolwiek aktywnością. Pusty dzisiejszy dzień nie przerywa jej, dopóki trwa.
- **Kolor kwadratu** zależy od najbardziej pracowitego dnia widocznego na wykresie.

## Prywatność

- Projekt nie ma własnego serwera, reklam ani analityki. Aplikacja łączy się tylko z GitHubem.
- Token jest zaszyfrowany kluczem z Android Keystore i trafia tylko do `api.github.com`. Wylogowanie usuwa go z telefonu.
- Z GitHuba aplikacja czyta Twój login, adres zdjęcia profilowego i liczbę aktywności w każdym dniu. Nie czyta kodu ani nazw repozytoriów.
- Ustawienia i pobrane liczby zostają na telefonie. Może je objąć kopia zapasowa Androida.
- Po otwarciu aplikacja pyta też GitHuba o nowe wersje, a pobiera je za Twoją zgodą. Jak każda strona, GitHub widzi Twój adres IP.

## Technologie

- **Aplikacja:** Kotlin, Jetpack Compose z Material 3, Glance w widżecie, WorkManager do odświeżania i powiadomień.
- **Dane:** GitHub GraphQL API przez Retrofit i kotlinx.serialization, DataStore na ustawienia, AndroidX Security Crypto na token.
- **Webowa makieta:** TypeScript, React, TanStack Start, Tailwind CSS, shadcn/ui.

## Dla deweloperów

To samo sprawdza CI:

```bash
cd android && ./gradlew testDebugUnitTest assembleDebug   # aplikacja
bun install && bun run lint && bun run test && bun run build   # makieta, w głównym folderze
```

`bun run dev` uruchamia makietę w przeglądarce.

| Ścieżka | Co tam jest |
|---|---|
| `android/app/src/main/kotlin/com/commitpulse/app/widget/` | Oba widżety i ich pięć trybów |
| `…/data/` | Statystyki i układ widżetu, bez kodu Androida |
| `…/github/` | Klient GraphQL i przechowywanie tokenu |
| `…/settings/` | Ustawienia widżetu (DataStore) |
| `…/work/` | Odświeżanie i powiadomienia (WorkManager) |
| `…/ui/` | Ekrany aplikacji: podgląd, personalizacja, powiadomienia, konto |
| `…/update/` | Aktualizacje z wnętrza aplikacji |
| `src/` | Webowa makieta: widżet, ramka telefonu, powiadomienie i generator zmyślonych danych |
| `docs/screenshots/` | Obrazy użyte w plikach README, po angielsku (`en`) i po polsku (`pl`) |
| `docs/assets/` | Schemat działania aplikacji w obu językach |

## Status projektu

Projekt aktywny. Znane ograniczenia:

- GitHub podaje jedną liczbę na dzień, bez podziału na commity, pull requesty i review. Przełączniki **Źródła aktywności** w zakładce **Konto** jeszcze niczego nie zmieniają.
- Zalogujesz się tylko tokenem. Logowanie przyciskiem GitHuba wymagałoby własnego serwera.
- Wszystkie widżety mają wspólne ustawienia.

## Licencja

[MIT](LICENSE).
