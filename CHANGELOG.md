# Zmiany

Te same opisy pokazuje aplikacja przed aktualizacją i po niej.

## 1.4.0

### Język
- Aplikacja, widget i powiadomienia są też po angielsku. Język jest taki jak w telefonie, a w zakładce Konto możesz wybrać inny. Ustawienia i pobrane dane zostają bez zmian.

### Poprawki
- Aplikacja nie zamyka się już przy każdym uruchomieniu po niepełnym wpisaniu godziny podsumowania, na przykład po skasowaniu trzech znaków z „09:00”. Zapisuje się tylko poprawna godzina, a błędna z wcześniejszej wersji zamienia się na 09:00.

### Aktualizacje
- Aplikacja sama proponuje nową wersję i wypisuje wszystkie zmiany od tej, którą masz, także z pominiętych wersji. Pobiera ją, sprawdza i instaluje bez wychodzenia na GitHuba.
- Po aktualizacji raz pokazuje się „Co nowego”, a cała historia zmian jest w zakładce Konto.
- Aplikacja raz na dobę sama sprawdza w tle, czy jest nowa wersja, i wysyła powiadomienie z listą zmian i przyciskiem „Zaktualizuj”. Przełącznik jest w sekcji „Aktualizacje”.

### Wygląd
- Animowany ekran startowy: kwadraty heatmapy zapalają się po kolei i raz pulsują. Na dole jest logo NullPointer Studio (Android 12 i nowsze). Znak studia jest też na końcu zakładki Konto.
- Nazwy zakładek nie łamią się już w połowie słowa, a przełączniki w „Alertach dodatkowych” mieszczą się w karcie, także przy dużej czcionce.
- Karta „Ostatnie 14 dni” mieści się na węższych ekranach. Wcześniej ucinała najnowsze dni, z dzisiejszym włącznie.
- Widget nie ucina już treści, także przy dużej czcionce. Wcześniej w niższych widgetach znikał dół: zmiana tygodniowa w Liczniku, seria w Pierścieniu celu albo kawałek wykresu. Gdy brakuje miejsca, widget pokazuje mniej, ale nic nie jest przycięte.
- Podgląd widgetu 2×1 w aplikacji mieści się na węższych ekranach. Wcześniej ucinał najnowsze tygodnie.
- W jasnym motywie widać też wyłączone przełączniki. Wcześniej ich obrys zlewał się z kartą.
- Na Androidzie 15 i nowszych tytuł nie chowa się już pod zegarem, a w jasnym trybie godzina i bateria są czytelne.

### English

- The app, the widget and the notifications are in English too. The language follows the phone, and you can pick another one in the Account tab. Your settings and downloaded data stay as they were.
- The app no longer closes at every start after the summary time was typed only in part, for example after deleting three characters of “09:00”. Only a correct time is saved, and a wrong one from an earlier version becomes 09:00.
- The app offers a new version by itself and lists all the changes since the one you have, skipped versions included. It downloads, checks and installs it without a trip to GitHub.
- After an update, “What's new” shows up once. The whole history of changes is in the Account tab.
- Once a day the app checks in the background for a new version and sends a notification with the list of changes and an “Update” button. The switch is in the “Updates” section.
- Animated start screen: the squares of the heatmap light up one by one and pulse once. The NullPointer Studio logo is at the bottom (Android 12 and newer). The studio mark is also at the end of the Account tab.
- Tab names no longer break in the middle of a word, and the switches in “More alerts” fit inside the card, also with a large font.
- The “Last 14 days” card fits narrower screens. It used to cut off the most recent days, today included.
- The widget no longer cuts off its content, also with a large font. Shorter widgets used to lose the bottom: the weekly change in Counter, the streak in Goal ring or a part of the chart. When there is not enough room, the widget shows less, but nothing is clipped.
- The preview of the 2×1 widget in the app fits narrower screens. It used to cut off the most recent weeks.
- In light mode you can also see switches that are off. Their outline used to blend into the card.
- On Android 15 and newer the title no longer hides under the clock, and in light mode the clock and the battery are readable.

## 1.3.1 (2026-11-19)

### Co nowego

- **Widget można zmniejszyć do 1×1.** Wcześniej launcher nie pozwalał zejść poniżej dwóch komórek; teraz (`minResizeWidth/Height` = 40dp) da się go zmniejszyć do jednej komórki. W tym rozmiarze adaptacyjny układ z v1.2.1 pokazuje samą heatmapę, bez nagłówka.
- W zakładce Podgląd widget na żywo jest pokazywany w trzech rozmiarach: 1×1, 1×2 i 2×1.

## 1.3.0 (2026-09-27)

### Co nowego

#### Wybór liczby tygodni na heatmapie
Nowa opcja w Personalizacji: **Auto / 4 / 8 / 12 / 16 / 26 / 52 tygodnie**. Mniej tygodni = większe kwadraty; widget sam wybiera układ, w którym kwadraty są największe. „Auto” mieści tyle tygodni, ile pozwala rozmiar widgetu. Aplikacja pobiera teraz rok historii, więc opcja 52 tygodni ma pełne dane.

#### Wiarygodne wskaźniki
- **Trend pokazuje domyślnie różnicę** (np. **+29** = o 29 kontrybucji więcej w ostatnich 7 dniach niż w 7 dniach wcześniej) zamiast procentu, który przy małej bazie bywa ogromny (6 → 35 = +483%). Procent można włączyć w „Wskaźnik trendu”; gdy poprzedni okres był pusty, procentu nie da się policzyć i zawsze widać różnicę (koniec z fałszywym „+100%”).
- **Nowa karta „Skąd te liczby?”** (zakładka Podgląd) — każdy wskaźnik rozpisany na konkretne daty i liczby, wyjaśnienie, jak jest liczony, źródło danych i czas ostatniej synchronizacji.
- **Seria nie urywa się rano** — brak kontrybucji dziś nie przerywa serii, dopóki dzień trwa.
- Wskaźniki liczone są po datach, więc luki w danych ani nieaktualna synchronizacja nie przesuwają porównania i nie pokazują starej liczby jako „dziś”.
- **Poprawka: cotygodniowe podsumowanie zawsze pokazywało „+100%”.** Teraz porównuje miniony tydzień Pn–Nd z tygodniem wcześniej i podaje konkretne liczby.
- Alert „Seria zagrożona” najpierw pobiera świeże dane i odzywa się tylko wtedy, gdy faktycznie masz serię do stracenia.

#### Styl minimalistyczny
Przełącznik w Personalizacji: sama siatka, krzywa, liczba albo pierścień — bez etykiet, trendu i serii.

#### Material You
Przełącznik w Personalizacji (Android 12+): kolory widgetu i aplikacji dopasowane do tapety. Po zmianie tapety widget przerysowuje się z nowymi kolorami.

#### Pozostałe
- Podgląd w aplikacji renderuje prawdziwy widget (ten sam kod co na ekranie głównym) w rozmiarach 1×2 i 2×1.
- Długie rzędy opcji zawijają się zamiast wychodzić poza ekran; lepiej widoczne przełączniki w ciemnym motywie.

## 1.2.1 (2026-09-27)

### Co nowego

Poprawki wyglądu i skalowania widgetu, sprawdzone na prawdziwym widgecie 1×2 na telefonie.

- **Nic się już nie ucina** — siatka heatmapy gubiła wiersze i kolumny (Glance obcina każdy wiersz/kolumnę układu do 10 elementów), a w wąskim widgecie ostatnia kolumna wychodziła poza krawędź. Siatka jest teraz rysowana w dokładnie takim rozmiarze, jaki się mieści.
- **Układ kalendarza w wąskim widgecie** — w pionowym widgecie 1×2 tygodnie układają się w wiersze Pn–Nd, więc widać ok. 14 tygodni historii zamiast 2–3 kolumn. Szerokie widgety zachowują układ jak na GitHubie.
- **Czytelny nagłówek** — licznik dnia, zmiana tydzień do tygodnia i seria układają się w 1, 2 lub 3 linie zależnie od dostępnego miejsca (z uwzględnieniem systemowego rozmiaru czcionki). Tekst nigdy się nie zawija, a etykiety nie kurczą się poniżej czytelnego rozmiaru.
- **Pozostałe tryby dopasowane do rozmiaru** — Licznik i Pierścień celu dobierają wielkość liczby i skracają napisy, gdy brakuje miejsca; Sparkline ma naturalne proporcje zamiast rozciągniętej krzywej; Heatmapa 30 dni pokazuje pełne tygodnie.
- **Widget reaguje od razu** — zmiana trybu, koloru czy tła w aplikacji, ręczne odświeżenie oraz logowanie/wylogowanie są widoczne na widgecie natychmiast, a nie dopiero przy kolejnej synchronizacji (do godziny).
- Sparkline znów rysuje ustawiony zakres dni (7/14/30) zamiast całej historii.
- Podgląd widgetu w zakładce Personalizacja znów pokazuje siatkę.

## 1.2.0 (2026-09-27)

**Aktualizacja z v1.1.0 / v1.0.0 wymaga odinstalowania poprzedniej wersji.** Ta wersja jest podpisana nowym certyfikatem, więc Android nie zainstaluje jej „na” starej. Po odinstalowaniu trzeba ponownie zalogować się tokenem GitHub i ustawić personalizację. Kolejne wersje będą już aktualizować się normalnie.

### Co nowego

- **Widget 1×2 (pionowy)** — nowy, osobny wpis w selektorze widgetów: „Commit Pulse (1×2, pionowy)”. Wąski i wysoki, idealny, gdy na ekranie głównym zostało miejsce tylko na jedną kolumnę. Istniejący widget 2×1 działa jak dotąd.
- **Poprawne skalowanie w każdym rozmiarze** — sparkline i pierścień celu są teraz rysowane w rzeczywistym rozmiarze widgetu (wcześniej były rozciąganymi bitmapami o stałej wielkości). W wąskich widgetach układ przechodzi z poziomego na pionowy, a czcionki skalują się proporcjonalnie do szerokości. W bardzo niskich widgetach heatmapa dostaje całą wysokość.
- **Własny kolor HEX** — paleta „Własny” w zakładce Personalizacja: wpisz kolor (`#RGB` lub `#RRGGBB`), a aplikacja wygeneruje z niego 5-stopniową skalę heatmapy w stylu GitHuba. Pole na bieżąco sprawdza format i pokazuje podgląd koloru.

## 1.1.0 (2026-07-31)

### Co nowego

- **Heatmapa jak na GitHubie** — widget renderuje się teraz w swoim rzeczywistym rozmiarze na ekranie głównym (nie w tiny zadeklarowanym minimum), a heatmapa to prawdziwa siatka 7 wierszy × N tygodni, nie jednorzędowy pasek. Powiększenie widgetu pokazuje więcej tygodni historii.
- **Heatmapa dominuje wizualnie** — licznik dnia i seria to teraz mały, kompaktowy nagłówek nad siatką, zgodnie z tym, na czym najbardziej zależy.
- To samo w trybie „Heatmapa 30 dni” i w podglądzie wewnątrz aplikacji (zakładka Podgląd).
- Okno pobierania historii z GitHub GraphQL: 100 → 140 dni, żeby było czym wypełnić szerszą siatkę.
- **Dynamiczne porównanie 7 dni** — istniejąca logika (ostatnie 7 dni vs poprzednie 7, nie kalendarzowy tydzień) była już właściwym podejściem; poprawione tylko mylące etykiety UI („vs ub. tydz.” → „vs poprz. 7 dni”).
- **Motywujące powiadomienia** — nowe powiadomienia o kamieniach milowych serii (3, 7, 14, 30, 50, 100+ dni) i o nowym rekordzie dnia, z przełącznikiem w zakładce Powiadomienia.

## 1.0.0 (2026-07-29)

Pierwsze wydanie natywnej aplikacji Android — portu web makiety z `src/` na Kotlin.

### Co w środku
- Widget 2×1 (Jetpack Glance) z 5 trybami: heatmapa + liczba, sparkline, licznik, pierścień celu, heatmapa 30 dni
- Prawdziwe dane z GitHub GraphQL API (`contributionsCollection`), logowanie przez Personal Access Token szyfrowany w Android Keystore
- Aplikacja konfiguracyjna (Jetpack Compose / Material 3): Podgląd, Personalizacja, Powiadomienia, Konto
- WorkManager: auto-odświeżanie (15 min / 1h / 6h), cotygodniowe podsumowanie, alert zagrożonej serii, alert celu dziennego
