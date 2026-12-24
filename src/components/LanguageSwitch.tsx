import { useRouter } from "@tanstack/react-router";
import { chooseLanguage, useLanguage } from "@/lib/language";
import { cn } from "@/lib/utils";

export function LanguageSwitch() {
  const { choice, tr } = useLanguage();
  const router = useRouter();

  const options = [
    { value: null, label: tr("languageAuto") },
    { value: "pl", label: "Polski" },
    { value: "en", label: "English" },
  ] as const;

  return (
    <div role="group" aria-label={tr("language")} className="flex flex-wrap gap-1">
      {options.map(({ value, label }) => (
        <button
          key={label}
          lang={value ?? undefined}
          aria-pressed={value === choice}
          onClick={() => {
            chooseLanguage(value);
            // The page title and description come from the route, so they are read again.
            void router.invalidate();
          }}
          className={cn(
            "rounded-full px-3 py-1 text-xs transition-colors",
            value === choice
              ? "bg-secondary text-foreground"
              : "text-muted-foreground hover:text-foreground",
          )}
        >
          {label}
        </button>
      ))}
    </div>
  );
}
