/**
 * All texts of the mockup in Polish and English.
 * Product names (Commit Pulse, GitHub green) stay the same in both.
 */

export const LANGUAGES = ["pl", "en"] as const;
export type Language = (typeof LANGUAGES)[number];

/** A text, or its forms for different numbers. `{n}` stands for the number. */
export type Text = string | ({ other: string } & Partial<Record<Intl.LDMLPluralRule, string>>);

const en = {
  // Header and page description
  siteTitle: "Commit Pulse — mockup of a 2x1 Android widget",
  siteDescription:
    "Interactive mockup of a 2x1 widget with a commit heatmap, today’s count, the streak and a week-over-week comparison, plus the screens of the settings app.",
  siteShortDescription:
    "A 14-day heatmap, a big commit count, the streak and the week-over-week change — a clickable widget configurator.",
  eyebrow: "Mockup · Android widget 2×1",
  intro:
    "A 14-day heatmap, a big count of today’s commits and the streak in the corner, with a week-over-week comparison below. The other modes can be switched in the app.",
  today: "today",
  streak: "streak",
  weekOverWeek: "w/w",
  days: { one: "{n} day", other: "{n} days" },
  language: "Language",
  languageAuto: "System default",

  // Tabs
  tabPreview: "Preview",
  tabStyle: "Customise",
  tabNotify: "Notifications",
  tabAccount: "Account",

  // Preview
  modes: "Mode",
  modesHint: "Click to see it on the home screen.",
  modeHeatmap: "Heatmap + number",
  modeHeatmapDetails: "14 days, today’s count, streak — recommended",
  modeSparkline: "Sparkline",
  modeSparklineDetails: "14-day line + today’s count",
  modeCounter: "Counter",
  modeCounterDetails: "Big number and the week-over-week change",
  modeGoal: "Goal ring",
  modeGoalDetails: "Progress towards the daily goal",
  modeHeatmap30: "30-day heatmap",
  modeHeatmap30Details: "Compact, just the rhythm of your work",

  // Widget
  versusLastWeek: "vs last wk",
  commits: { one: "commit", other: "commits" },
  commitsToday: "today",
  goalPerDay: "goal {n}/day",
  streakDays: { one: "{n}-day streak", other: "{n}-day streak" },

  // Style
  livePreview: "Live preview · 180 × 70 dp",
  palette: "Palette",
  surface: "Widget background",
  surfaceTransparent: "Transparent",
  surfaceCard: "Card",
  surfaceDark: "Dark card",
  goal: { one: "Daily goal — {n} commit", other: "Daily goal — {n} commits" },
  range: "Days shown",
  refresh: "Refresh",
  refresh15m: "15 min",
  refresh1h: "1 hour",
  refresh6h: "6 hours",
  tapAction: "When you tap the widget",
  tapApp: "Open the app",
  tapProfile: "GitHub profile",
  tapRefresh: "Refresh",

  // Notifications
  mondayMorning: "Mon 9:00",
  swipeHint: "Swipe to dismiss · Open the summary",
  now: "now",
  lastWeekCommits: { one: "Last week: {n} commit", other: "Last week: {n} commits" },
  versusPreviousWeek: "vs the previous week",
  digest: "Weekly summary",
  digestHint: "Sent when the week is over.",
  digestSwitch: "Send a weekly summary",
  day: "Day",
  hour: "Time",
  alerts: "More alerts",
  alertStreak: "Streak at risk",
  alertStreakDetails: "A ping at 20:00 if there is no commit today.",
  alertGoal: "Daily goal reached",
  alertGoalDetails: {
    one: "A short note after {n} commit.",
    other: "A short note after {n} commits.",
  },
  last14: "Last 14 days",
  last14Hint: "The data behind the week-over-week change.",
  thisWeek: "This week:",
  previousWeek: "Previous:",

  // Account
  connect: "Connect to GitHub",
  connectHint: "A mockup — nothing is really connected.",
  signIn: "Sign in with GitHub (OAuth)",
  or: "or",
  tokenLabel: "Personal access token (scope: read:user, repo)",
  saveToken: "Save the token",
  sources: "Activity sources",
  sourcePublic: "Public commits",
  sourcePrivate: "Private commits",
  sourcePulls: "Pull requests",
  sourceReviews: "Reviews",

  // Error pages
  notFound: "Page not found",
  notFoundDetails: "The page you're looking for doesn't exist or has been moved.",
  loadFailed: "This page didn't load",
  loadFailedDetails: "Something went wrong on our end. You can try refreshing or head back home.",
  tryAgain: "Try again",
  goHome: "Go home",
} satisfies Record<string, Text>;

export type TextKey = keyof typeof en;

const pl: Record<TextKey, Text> = {
  // Header and page description
  siteTitle: "Commit Pulse — makieta widgetu 2x1 na Androida",
  siteDescription:
    "Interaktywna makieta widgetu 2x1 z heatmapą commitów, licznikiem dnia, serią i porównaniem tydzień do tygodnia oraz ekranami aplikacji konfiguracyjnej.",
  siteShortDescription:
    "Heatmapa 14 dni, duża liczba commitów, streak i delta tydzień/tydzień — klikalny konfigurator widgetu.",
  eyebrow: "Makieta · Android widget 2×1",
  intro:
    "Heatmapa 14 dni + duża liczba commitów dzisiaj + seria w rogu, a pod spodem porównanie tydzień do tygodnia. Reszta trybów przełączalna w aplikacji.",
  today: "dziś",
  streak: "seria",
  weekOverWeek: "w/w",
  days: { one: "{n} dzień", few: "{n} dni", many: "{n} dni", other: "{n} dni" },
  language: "Język",
  languageAuto: "Jak w systemie",

  // Tabs
  tabPreview: "Podgląd",
  tabStyle: "Personalizacja",
  tabNotify: "Powiadomienia",
  tabAccount: "Konto",

  // Preview
  modes: "Tryb wizualizacji",
  modesHint: "Kliknij, żeby zobaczyć podmianę na ekranie głównym.",
  modeHeatmap: "Heatmapa + liczba",
  modeHeatmapDetails: "14 dni, licznik dnia, streak — rekomendowany",
  modeSparkline: "Sparkline",
  modeSparklineDetails: "Krzywa 14 dni + licznik dnia",
  modeCounter: "Licznik",
  modeCounterDetails: "Duża liczba i delta tydzień/tydzień",
  modeGoal: "Pierścień celu",
  modeGoalDetails: "Postęp do celu dziennego",
  modeHeatmap30: "Heatmapa 30 dni",
  modeHeatmap30Details: "Kompaktowa, sam rytm pracy",

  // Widget
  versusLastWeek: "vs ub. tydz.",
  commits: { one: "commit", few: "commity", many: "commitów", other: "commitów" },
  commitsToday: "dzisiaj",
  goalPerDay: "cel {n}/dzień",
  streakDays: {
    one: "seria {n} dzień",
    few: "seria {n} dni",
    many: "seria {n} dni",
    other: "seria {n} dni",
  },

  // Style
  livePreview: "Podgląd na żywo · 180 × 70 dp",
  palette: "Paleta",
  surface: "Tło widgetu",
  surfaceTransparent: "Przezroczyste",
  surfaceCard: "Karta",
  surfaceDark: "Ciemna karta",
  goal: {
    one: "Cel dzienny — {n} commit",
    few: "Cel dzienny — {n} commity",
    many: "Cel dzienny — {n} commitów",
    other: "Cel dzienny — {n} commitów",
  },
  range: "Zakres dni",
  refresh: "Odświeżanie",
  refresh15m: "15 min",
  refresh1h: "1 godz.",
  refresh6h: "6 godz.",
  tapAction: "Akcja tapnięcia",
  tapApp: "Otwórz aplikację",
  tapProfile: "Profil GitHub",
  tapRefresh: "Odśwież",

  // Notifications
  mondayMorning: "Pon 9:00",
  swipeHint: "Przesuń, aby odrzucić · Otwórz podsumowanie",
  now: "teraz",
  lastWeekCommits: {
    one: "Ubiegły tydzień: {n} commit",
    few: "Ubiegły tydzień: {n} commity",
    many: "Ubiegły tydzień: {n} commitów",
    other: "Ubiegły tydzień: {n} commitów",
  },
  versusPreviousWeek: "vs poprzedni tydzień",
  digest: "Podsumowanie tygodnia",
  digestHint: "Wysyłane po zamknięciu minionego tygodnia.",
  digestSwitch: "Włącz cotygodniowe podsumowanie",
  day: "Dzień",
  hour: "Godzina",
  alerts: "Alerty dodatkowe",
  alertStreak: "Seria zagrożona",
  alertStreakDetails: "Ping o 20:00, jeśli dziś brak commita.",
  alertGoal: "Cel dzienny osiągnięty",
  alertGoalDetails: {
    one: "Krótkie potwierdzenie po {n} commicie.",
    few: "Krótkie potwierdzenie po {n} commitach.",
    many: "Krótkie potwierdzenie po {n} commitach.",
    other: "Krótkie potwierdzenie po {n} commitach.",
  },
  last14: "Ostatnie 14 dni",
  last14Hint: "Dane, na których liczona jest delta tydzień/tydzień.",
  thisWeek: "Ten tydzień:",
  previousWeek: "Poprzedni:",

  // Account
  connect: "Połącz z GitHub",
  connectHint: "Makieta — brak realnej integracji.",
  signIn: "Zaloguj przez GitHub (OAuth)",
  or: "albo",
  tokenLabel: "Personal Access Token (scope: read:user, repo)",
  saveToken: "Zapisz token",
  sources: "Źródła aktywności",
  sourcePublic: "Commity publiczne",
  sourcePrivate: "Commity prywatne",
  sourcePulls: "Pull requesty",
  sourceReviews: "Review'y",

  // Error pages
  notFound: "Nie ma takiej strony",
  notFoundDetails: "Strona, której szukasz, nie istnieje albo została przeniesiona.",
  loadFailed: "Strona się nie wczytała",
  loadFailedDetails: "Coś poszło nie tak po naszej stronie. Odśwież stronę albo wróć na początek.",
  tryAgain: "Spróbuj ponownie",
  goHome: "Strona główna",
};

export const TEXTS: Record<Language, Record<TextKey, Text>> = { pl, en };

export function translate(language: Language, key: TextKey, n?: number): string {
  const text = TEXTS[language][key];
  const form =
    typeof text === "string"
      ? text
      : (text[new Intl.PluralRules(language).select(n ?? 0)] ?? text.other);
  return n === undefined ? form : form.replace("{n}", String(n));
}

/** Two-letter names of the days, from Monday. */
export const WEEKDAYS: Record<Language, string[]> = {
  pl: ["Pn", "Wt", "Śr", "Cz", "Pt", "So", "Nd"],
  en: ["Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"],
};

export const LANGUAGE_COOKIE = "commit-pulse-lang";

/** The language picked by the visitor, or null when the page should follow the system. */
export function chosenLanguage(cookies: string | null | undefined): Language | null {
  const value = new RegExp(`(?:^|;\\s*)${LANGUAGE_COOKIE}=(\\w+)`).exec(cookies ?? "")?.[1];
  return LANGUAGES.find((language) => language === value) ?? null;
}

/** Polish for Polish, English for any other language. Takes `Accept-Language` or a single tag. */
export function systemLanguage(preferred: string | null | undefined): Language {
  return /^\s*pl\b/i.test(preferred ?? "") ? "pl" : "en";
}

export function requestLanguage(request: Request): Language {
  return (
    chosenLanguage(request.headers.get("cookie")) ??
    systemLanguage(request.headers.get("accept-language"))
  );
}
