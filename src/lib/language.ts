import { useSyncExternalStore } from "react";
import { createIsomorphicFn } from "@tanstack/react-start";
import { getRequest } from "@tanstack/react-start/server";
import {
  LANGUAGE_COOKIE,
  chosenLanguage,
  requestLanguage,
  systemLanguage,
  translate,
  type Language,
  type TextKey,
} from "./i18n";

/**
 * The server picks the language from the request, so the page arrives translated.
 * The browser starts from what the server sent (`<html lang>`) and keeps it from then on.
 */
let current: Language | undefined;
const listeners = new Set<() => void>();

export const getLanguage = createIsomorphicFn()
  .server((): Language => requestLanguage(getRequest()))
  .client((): Language => (current ??= document.documentElement.lang === "pl" ? "pl" : "en"));

const getChoice = createIsomorphicFn()
  .server((): Language | null => chosenLanguage(getRequest().headers.get("cookie")))
  .client((): Language | null => chosenLanguage(document.cookie));

function show(language: Language) {
  current = language;
  listeners.forEach((listener) => listener());
}

/** Remembers the choice for a year; null goes back to the system language. */
export function chooseLanguage(choice: Language | null) {
  document.cookie = `${LANGUAGE_COOKIE}=${choice ?? ""}; path=/; max-age=${choice ? 31536000 : 0}; samesite=lax`;
  show(choice ?? systemLanguage(navigator.language));
}

function subscribe(listener: () => void) {
  const onSystemChange = () => {
    if (!getChoice()) show(systemLanguage(navigator.language));
  };
  listeners.add(listener);
  window.addEventListener("languagechange", onSystemChange);
  return () => {
    listeners.delete(listener);
    window.removeEventListener("languagechange", onSystemChange);
  };
}

export function useLanguage() {
  const language = useSyncExternalStore(subscribe, getLanguage, getLanguage);
  const choice = useSyncExternalStore(subscribe, getChoice, getChoice);
  return { language, choice, tr: (key: TextKey, n?: number) => translate(language, key, n) };
}

/** For page titles and descriptions, which are set outside of components. */
export function tr(key: TextKey): string {
  return translate(getLanguage(), key);
}
