# BrainRot — Minecraft Java 26.3 plugin

Say Instagram brainrot in chat, get kicked or cursed. The offending message
never reaches chat.

- **Punishment (default: 50/50 random):** kick, **or** a random debuff for
  60 seconds — Blindness, Nausea, Slowness, Weakness, Mining Fatigue,
  Hunger, Darkness, Levitation, Poison, Unluck.
- **41 banned words/phrases by default:** diddy, 67, 6-7, sigma, goon,
  gooning, gooner, skibidi, ohio, rizz, gyatt, fanum tax, mewing, grimace
  shake, baby gronk, rizzler, aura farming, mogging, chopped, unc, edging,
  glazing, yapping, bussin, brainrot, tralalero tralala, tung tung sahur,
  bombardiro crocodilo, chimpanzini bananini, ballerina cappuccina,
  kai cenat, ishowspeed, and more — see `config.yml`.
- **Matching is case-insensitive with word boundaries:** `67` fires on
  "67!" but not "670" or "167". Plurals/possessives count ("sigmas",
  "diddy's"). "goon" does *not* catch "gooning" — every form is listed
  separately, so add the forms you want.
- **No WITHER by default** — it can kill. Add it to `debuffs` in
  `config.yml` if you want it lethal.
- **5-second punish cooldown** per player, so one message can't stack
  punishments.

## Install

1. Drop `BrainRot-1.0.0.jar` into your server's `plugins/` folder.
2. Restart the server (first run only — after that, everything is live).
3. That's it. Works on Paper / Purpur / Spigot **26.3** (Java 21+).

## Configure on the fly — no restart needed

Everything below is live, and in-game changes are written back to
`config.yml`, so they survive restarts. You can also edit `config.yml`
directly and run `/brainrot reload`.

| Command | What it does |
|---|---|
| `/brainrot toggle` | Turn the whole plugin on/off (saved) |
| `/brainrot on` / `/brainrot off` | Same, explicit |
| `/brainrot reload` | Re-read `config.yml` from disk |
| `/brainrot status` | Show enabled / mode / words / duration |
| `/brainrot add <word>` | Ban a word live, e.g. `/brainrot add ohio` |
| `/brainrot remove <word>` | Unban a word live |
| `/brainrot list` | List all banned words |
| `/brainrot mode <kick\|potion\|random>` | Punishment mode, live |
| `/brainrot chance <0-100>` | Kick % when mode is `random` (default 50) |
| `/brainrot duration <seconds>` | Debuff length, live (default 60) |

Alias: `/br`. All commands need `brainrot.admin` (ops by default).

## Permissions

- `brainrot.admin` — use `/brainrot` (default: op)
- `brainrot.bypass` — immune to punishments (default: nobody)

## Config (`plugins/BrainRot/config.yml`)

`enabled`, `punishment-mode`, `kick-chance`, `potion-duration-seconds`,
`potion-amplifier`, `punish-cooldown-seconds`, `cancel-message`,
`kick-message` / `potion-message` / `warn-message` (`%word%`, `%effect%`,
`%seconds%`), plus the `words` and `debuffs` lists.

One honest trade-off: banning the number **67** means any standalone "67"
in chat triggers it — "I need 67 diamonds" included. If that's too
aggressive, `/brainrot remove 67`.

## Build

```bash
./gradlew build        # needs internet (Spigot API 26.3)
# or offline, with a Spigot API jar:
./build.sh /path/to/spigot-api.jar
```

## Verified

- Compiled against Spigot API `26.3-R0.1-SNAPSHOT` (Paper 26.3 API),
  Java 21 class files.
- Word matching: 9/9 unit tests pass (`WordMatcherTest`).
- Jar verified: `plugin.yml` parses, `api-version: 26.3`, 41 words,
  10 debuffs, main class `dev.brainrot.BrainRotPlugin`.
- Not live-tested on a running server yet — drop it in, say "sigma" in
  chat, and confirm you get kicked or cursed.
