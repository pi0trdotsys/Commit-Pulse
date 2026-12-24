import { expect, test } from "bun:test";
import { readFileSync, readdirSync } from "node:fs";
import { join } from "node:path";
import { renderErrorPage } from "../src/lib/error-page";
import {
  LANGUAGES,
  TEXTS,
  WEEKDAYS,
  chosenLanguage,
  requestLanguage,
  systemLanguage,
  translate,
  type Language,
  type TextKey,
} from "../src/lib/i18n";

const src = join(import.meta.dir, "..", "src");
// Everything except the dictionary and the shadcn/ui library, which has no texts of this app.
const files = (readdirSync(src, { recursive: true }) as string[])
  .filter((file) => /\.tsx?$/.test(file))
  .filter((file) => file !== join("lib", "i18n.ts") && !file.startsWith(join("components", "ui")))
  .map((file) => ({ file, code: readFileSync(join(src, file), "utf8") }));

const keys = Object.keys(TEXTS.en) as TextKey[];
const forms = (language: Language, key: TextKey) => {
  const text = TEXTS[language][key];
  return typeof text === "string" ? [text] : Object.values(text);
};

test("both languages have the same texts and none is empty", () => {
  expect(Object.keys(TEXTS.pl).sort()).toEqual(Object.keys(TEXTS.en).sort());
  for (const key of keys) {
    const numbered = forms("en", key).some((text) => text.includes("{n}"));
    for (const language of LANGUAGES) {
      for (const text of forms(language, key)) {
        expect(text.trim(), `${language}.${key}`).not.toBe("");
        expect(text.includes("{n}"), `${language}.${key}`).toBe(numbered);
      }
    }
  }
});

test("every counted text has all the forms its language needs", () => {
  for (const language of LANGUAGES) {
    const needed = new Intl.PluralRules(language).resolvedOptions().pluralCategories.sort();
    for (const key of keys) {
      const text = TEXTS[language][key];
      if (typeof text === "object") {
        expect(Object.keys(text).sort(), `${language}.${key}`).toEqual(needed);
      }
    }
  }
  expect([1, 3, 8].map((n) => translate("pl", "goal", n))).toEqual([
    "Cel dzienny — 1 commit",
    "Cel dzienny — 3 commity",
    "Cel dzienny — 8 commitów",
  ]);
  expect([1, 3].map((n) => translate("en", "days", n))).toEqual(["1 day", "3 days"]);
});

test("every text is used", () => {
  const code = files.map((f) => f.code).join("\n");
  // Built from the setting: tr(`refresh${r}`)
  const built = ["refresh15m", "refresh1h", "refresh6h"];
  for (const key of keys) {
    if (!built.includes(key)) expect(code.includes(`"${key}"`), key).toBe(true);
  }
});

test("no Polish text outside the dictionary", () => {
  for (const { file, code } of files) expect(code, file).not.toMatch(/[ąćęłńóśźż]/i);
  expect(LANGUAGES.map((language) => WEEKDAYS[language].length)).toEqual([7, 7]);
});

test("no text written straight into the markup", () => {
  const names = ["Commit Pulse", "Commit&nbsp;Pulse", "404", "▮▮▮ ▲ 84%", "ghp_••••••••••••••••"];
  for (const { file, code } of files.filter((f) => f.file.endsWith(".tsx"))) {
    const texts = [...code.matchAll(/(?<!=)>\s*([^<>{}=;]*\p{L}{2}[^<>{}=]*?)\s*</gu)];
    const attributes = [...code.matchAll(/\b(?:aria-label|title|hint|alt|placeholder)="([^"]*)"/g)];
    for (const [, text] of [...texts, ...attributes]) expect(names, file).toContain(text as string);
  }
});

test("the system language decides until the visitor picks one", () => {
  expect(systemLanguage("pl-PL,pl;q=0.9,en;q=0.8")).toBe("pl");
  expect(systemLanguage("en-US,en;q=0.9,pl;q=0.8")).toBe("en");
  expect(systemLanguage("de-DE")).toBe("en");
  expect(systemLanguage(null)).toBe("en");

  expect(chosenLanguage("a=1; commit-pulse-lang=en; b=2")).toBe("en");
  expect(chosenLanguage("commit-pulse-lang=xx")).toBeNull();
  expect(chosenLanguage("not-commit-pulse-lang=pl")).toBeNull();
  expect(chosenLanguage(undefined)).toBeNull();

  const headers = { "accept-language": "pl-PL", cookie: "commit-pulse-lang=en" };
  expect(requestLanguage(new Request("http://localhost/", { headers }))).toBe("en");
});

test("the server error page is in the language of the visitor", () => {
  for (const language of LANGUAGES) {
    const html = renderErrorPage(language);
    expect(html).toContain(`<html lang="${language}">`);
    for (const key of ["loadFailed", "loadFailedDetails", "tryAgain", "goHome"] as const) {
      expect(html).toContain(translate(language, key));
    }
  }
});
