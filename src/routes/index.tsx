import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";

import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Slider } from "@/components/ui/slider";
import { Switch } from "@/components/ui/switch";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { WEEKDAYS, type TextKey } from "@/lib/i18n";
import { tr, useLanguage } from "@/lib/language";
import { cn } from "@/lib/utils";

import { PhoneFrame } from "@/components/widget/PhoneFrame";
import { LanguageSwitch } from "@/components/LanguageSwitch";
import { NotificationMock } from "@/components/widget/NotificationMock";
import { WidgetPreview, HeatmapStrip } from "@/components/widget/WidgetPreview";
import { HISTORY, lastN, streak, sum, todayCount, weekOverWeek } from "@/lib/mock-commits";
import {
  DEFAULT_SETTINGS,
  MODES,
  PALETTES,
  type Palette,
  type Range,
  type Surface,
  type WidgetSettings,
} from "@/lib/widget-settings";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: tr("siteTitle") },
      {
        name: "description",
        content: tr("siteDescription"),
      },
      { property: "og:title", content: tr("siteTitle") },
      {
        property: "og:description",
        content: tr("siteShortDescription"),
      },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" },
    ],
  }),
  component: Index,
});

function Chip({
  active,
  onClick,
  children,
}: {
  active: boolean;
  onClick: () => void;
  children: React.ReactNode;
}) {
  return (
    <button
      onClick={onClick}
      className={cn(
        "rounded-full border px-3 py-1.5 text-xs font-medium transition-colors",
        active
          ? "border-transparent bg-foreground text-background"
          : "border-border text-muted-foreground hover:text-foreground",
      )}
    >
      {children}
    </button>
  );
}

function Section({
  title,
  hint,
  children,
}: {
  title: string;
  hint?: string;
  children: React.ReactNode;
}) {
  return (
    <div className="space-y-3">
      <div>
        <h3 className="text-sm font-semibold">{title}</h3>
        {hint && <p className="text-xs text-muted-foreground">{hint}</p>}
      </div>
      {children}
    </div>
  );
}

function Index() {
  const { language, tr } = useLanguage();
  const [s, setS] = useState<WidgetSettings>(DEFAULT_SETTINGS);
  const set = <K extends keyof WidgetSettings>(k: K, v: WidgetSettings[K]) =>
    setS((prev) => ({ ...prev, [k]: v }));

  const wow = weekOverWeek();
  const pal = PALETTES[s.palette];

  return (
    <main className="min-h-screen bg-background text-foreground">
      <header className="border-b border-border/60">
        <div className="mx-auto flex max-w-6xl justify-end px-6 pt-4">
          <LanguageSwitch />
        </div>
        <div className="mx-auto flex max-w-6xl flex-wrap items-end justify-between gap-4 px-6 pb-8 pt-4">
          <div>
            <p className="text-xs uppercase tracking-[0.28em] text-muted-foreground">
              {tr("eyebrow")}
            </p>
            <h1 className="font-display mt-2 text-5xl leading-none tracking-tight">
              Commit&nbsp;Pulse
            </h1>
            <p className="mt-2 max-w-lg text-sm text-muted-foreground">{tr("intro")}</p>
          </div>
          <div className="flex gap-6 text-right">
            <Stat label={tr("today")} value={String(todayCount())} />
            <Stat label={tr("streak")} value={tr("days", streak())} />
            <Stat label={tr("days", 7)} value={String(sum(lastN(HISTORY, 7)))} />
            <Stat
              label={tr("weekOverWeek")}
              value={wow.label}
              accent={wow.direction === "down" ? "down" : "up"}
            />
          </div>
        </div>
      </header>

      <div className="mx-auto max-w-6xl px-6 py-10">
        <Tabs defaultValue="preview" className="gap-8">
          <TabsList className="grid w-full max-w-2xl grid-cols-4">
            <TabsTrigger className="px-1 text-[11px] sm:text-sm" value="preview">
              {tr("tabPreview")}
            </TabsTrigger>
            <TabsTrigger className="px-1 text-[11px] sm:text-sm" value="style">
              {tr("tabStyle")}
            </TabsTrigger>
            <TabsTrigger className="px-1 text-[11px] sm:text-sm" value="notify">
              {tr("tabNotify")}
            </TabsTrigger>
            <TabsTrigger className="px-1 text-[11px] sm:text-sm" value="account">
              {tr("tabAccount")}
            </TabsTrigger>
          </TabsList>

          {/* 1 — preview and modes */}
          <TabsContent value="preview" className="grid gap-10 lg:grid-cols-[auto_1fr]">
            <PhoneFrame>
              <WidgetPreview settings={s} scale={1.42} />
              <div className="mt-6 grid grid-cols-4 gap-4 opacity-60">
                {Array.from({ length: 8 }).map((_, i) => (
                  <div key={i} className="space-y-1.5">
                    <div className="aspect-square rounded-2xl bg-widget-surface/60" />
                    <div className="h-1.5 w-3/4 rounded-full bg-widget-surface/60" />
                  </div>
                ))}
              </div>
            </PhoneFrame>

            <div className="space-y-4">
              <Section title={tr("modes")} hint={tr("modesHint")}>
                <div className="space-y-3">
                  {MODES.map((m) => (
                    <button
                      key={m.id}
                      onClick={() => set("mode", m.id)}
                      className={cn(
                        "flex w-full items-center gap-5 rounded-2xl border p-4 text-left transition-colors",
                        s.mode === m.id
                          ? "border-foreground/40 bg-card"
                          : "border-border hover:border-foreground/25",
                      )}
                    >
                      <div className="shrink-0 overflow-hidden rounded-xl bg-widget-deep p-2">
                        <WidgetPreview settings={{ ...s, mode: m.id }} scale={0.78} />
                      </div>
                      <div>
                        <p className="text-sm font-semibold">{tr(m.name)}</p>
                        <p className="text-xs text-muted-foreground">{tr(m.desc)}</p>
                      </div>
                    </button>
                  ))}
                </div>
              </Section>
            </div>
          </TabsContent>

          {/* 2 — style */}
          <TabsContent value="style" className="grid gap-10 lg:grid-cols-[auto_1fr]">
            <div className="lg:sticky lg:top-8 lg:self-start">
              <div className="rounded-3xl bg-widget-deep p-6 ring-1 ring-widget-line">
                <WidgetPreview settings={s} scale={1.55} />
              </div>
              <p className="mt-3 text-xs text-muted-foreground">{tr("livePreview")}</p>
            </div>

            <div className="grid gap-8 sm:grid-cols-2">
              <Section title={tr("palette")}>
                <div className="flex flex-wrap gap-2">
                  {(Object.keys(PALETTES) as Palette[]).map((p) => (
                    <Chip key={p} active={s.palette === p} onClick={() => set("palette", p)}>
                      {PALETTES[p].name}
                    </Chip>
                  ))}
                </div>
                <div className="flex gap-1.5 pt-1">
                  {pal.heat.map((c) => (
                    <span key={c} className="size-6 rounded-md" style={{ background: c }} />
                  ))}
                </div>
              </Section>

              <Section title={tr("surface")}>
                <div className="flex flex-wrap gap-2">
                  {(
                    [
                      ["transparent", "surfaceTransparent"],
                      ["card", "surfaceCard"],
                      ["dark", "surfaceDark"],
                    ] as [Surface, TextKey][]
                  ).map(([v, label]) => (
                    <Chip key={v} active={s.surface === v} onClick={() => set("surface", v)}>
                      {tr(label)}
                    </Chip>
                  ))}
                </div>
              </Section>

              <Section title={tr("goal", s.goal)}>
                <Slider
                  value={[s.goal]}
                  min={1}
                  max={20}
                  step={1}
                  onValueChange={([v]) => set("goal", v)}
                />
              </Section>

              <Section title={tr("range")}>
                <div className="flex gap-2">
                  {([7, 14, 30] as Range[]).map((r) => (
                    <Chip key={r} active={s.range === r} onClick={() => set("range", r)}>
                      {tr("days", r)}
                    </Chip>
                  ))}
                </div>
              </Section>

              <Section title={tr("refresh")}>
                <div className="flex gap-2">
                  {(["15m", "1h", "6h"] as const).map((r) => (
                    <Chip key={r} active={s.refresh === r} onClick={() => set("refresh", r)}>
                      {tr(`refresh${r}`)}
                    </Chip>
                  ))}
                </div>
              </Section>

              <Section title={tr("tapAction")}>
                <div className="flex flex-wrap gap-2">
                  {(
                    [
                      ["app", "tapApp"],
                      ["profile", "tapProfile"],
                      ["refresh", "tapRefresh"],
                    ] as [WidgetSettings["tapAction"], TextKey][]
                  ).map(([v, label]) => (
                    <Chip key={v} active={s.tapAction === v} onClick={() => set("tapAction", v)}>
                      {tr(label)}
                    </Chip>
                  ))}
                </div>
              </Section>
            </div>
          </TabsContent>

          {/* 3 — notifications */}
          <TabsContent value="notify" className="grid gap-10 lg:grid-cols-[auto_1fr]">
            <PhoneFrame statusLabel={tr("mondayMorning")}>
              <NotificationMock settings={s} />
              <div className="mt-3 rounded-2xl bg-widget-surface/50 p-3 text-[11px] text-widget-muted">
                {tr("swipeHint")}
              </div>
            </PhoneFrame>

            <div className="space-y-8">
              <Section title={tr("digest")} hint={tr("digestHint")}>
                <Card className="flex flex-row items-center justify-between p-4">
                  <Label htmlFor="digest" className="text-sm">
                    {tr("digestSwitch")}
                  </Label>
                  <Switch
                    id="digest"
                    checked={s.weeklyDigest}
                    onCheckedChange={(v) => set("weeklyDigest", v)}
                  />
                </Card>

                <div className="flex flex-wrap items-end gap-4">
                  <div className="space-y-2">
                    <Label className="text-xs text-muted-foreground">{tr("day")}</Label>
                    <div className="flex gap-1.5">
                      {WEEKDAYS[language].map((d, i) => (
                        <Chip
                          key={d}
                          active={s.digestDay === i + 1}
                          onClick={() => set("digestDay", i + 1)}
                        >
                          {d}
                        </Chip>
                      ))}
                    </div>
                  </div>
                  <div className="w-28 space-y-2">
                    <Label className="text-xs text-muted-foreground">{tr("hour")}</Label>
                    <Input
                      type="time"
                      value={s.digestHour}
                      onChange={(e) => set("digestHour", e.target.value)}
                    />
                  </div>
                </div>
              </Section>

              <Section title={tr("alerts")}>
                <Card className="divide-y divide-border p-0">
                  <div className="flex items-center justify-between p-4">
                    <div>
                      <p className="text-sm">{tr("alertStreak")}</p>
                      <p className="text-xs text-muted-foreground">{tr("alertStreakDetails")}</p>
                    </div>
                    <Switch
                      checked={s.alertStreak}
                      onCheckedChange={(v) => set("alertStreak", v)}
                    />
                  </div>
                  <div className="flex items-center justify-between p-4">
                    <div>
                      <p className="text-sm">{tr("alertGoal")}</p>
                      <p className="text-xs text-muted-foreground">
                        {tr("alertGoalDetails", s.goal)}
                      </p>
                    </div>
                    <Switch checked={s.alertGoal} onCheckedChange={(v) => set("alertGoal", v)} />
                  </div>
                </Card>
              </Section>

              <Section title={tr("last14")} hint={tr("last14Hint")}>
                <div className="rounded-2xl bg-widget-deep p-5 ring-1 ring-widget-line">
                  <HeatmapStrip
                    days={lastN(HISTORY, 14)}
                    heat={pal.heat}
                    size={20}
                    gap={5}
                    radius={4}
                  />
                  <div className="mt-4 flex gap-6 text-xs text-muted-foreground">
                    <span>
                      {tr("thisWeek")} <span className="text-foreground">{wow.thisWeek}</span>
                    </span>
                    <span>
                      {tr("previousWeek")} <span className="text-foreground">{wow.lastWeek}</span>
                    </span>
                    <span style={{ color: pal.accent }}>{wow.label}</span>
                  </div>
                </div>
              </Section>
            </div>
          </TabsContent>

          {/* 4 — account */}
          <TabsContent value="account" className="max-w-md space-y-6">
            <Section title={tr("connect")} hint={tr("connectHint")}>
              <Card className="space-y-4 p-6">
                <Button className="w-full">{tr("signIn")}</Button>
                <div className="flex items-center gap-3 text-xs text-muted-foreground">
                  <span className="h-px flex-1 bg-border" /> {tr("or")}{" "}
                  <span className="h-px flex-1 bg-border" />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="pat" className="text-xs text-muted-foreground">
                    {tr("tokenLabel")}
                  </Label>
                  <Input id="pat" placeholder="ghp_••••••••••••••••" />
                </div>
                <Button variant="secondary" className="w-full">
                  {tr("saveToken")}
                </Button>
              </Card>
            </Section>

            <Section title={tr("sources")}>
              <Card className="divide-y divide-border p-0 text-sm">
                {(["sourcePublic", "sourcePrivate", "sourcePulls", "sourceReviews"] as const).map(
                  (x, i) => (
                    <div key={x} className="flex items-center justify-between p-4">
                      <span>{tr(x)}</span>
                      <Switch defaultChecked={i < 2} />
                    </div>
                  ),
                )}
              </Card>
            </Section>
          </TabsContent>
        </Tabs>
      </div>
    </main>
  );
}

function Stat({ label, value, accent }: { label: string; value: string; accent?: "up" | "down" }) {
  return (
    <div>
      <p
        className={cn("font-display text-3xl leading-none tracking-tight")}
        style={accent ? { color: `var(--trend-${accent})` } : undefined}
      >
        {value}
      </p>
      <p className="mt-1 text-[10px] uppercase tracking-[0.18em] text-muted-foreground">{label}</p>
    </div>
  );
}
