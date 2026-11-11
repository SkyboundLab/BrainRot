# BrainRot

Say a banned brainrot word in chat and the message never reaches chat. The player gets kicked or hit with a random debuff.

## Install

Drop `BrainRot-1.0.0.jar` into `plugins/` and restart. Works on Paper / Purpur / Spigot 26.3 (Java 21+).

## Commands

Alias `/br`. All need `brainrot.admin` (ops by default). Changes apply live and are saved to `config.yml`.

| Command | What it does |
|---|---|
| `/brainrot toggle` | Plugin on/off (saved) |
| `/brainrot on` / `off` | Same, explicit |
| `/brainrot reload` | Re-read config.yml |
| `/brainrot status` | Enabled, mode, words, duration |
| `/brainrot add <word>` | Ban a word live |
| `/brainrot remove <word>` | Unban a word live |
| `/brainrot list` | List banned words |
| `/brainrot mode <kick|potion|random>` | Punishment mode |
| `/brainrot chance <0-100>` | Kick % in random mode (default 50) |
| `/brainrot duration <seconds>` | Debuff length (default 60) |

## Permissions

- `brainrot.admin` (default: op): use `/brainrot`
- `brainrot.bypass` (default: nobody): immune to punishment

## Config

`plugins/BrainRot/config.yml`: `enabled`, `punishment-mode`, `kick-chance`, `potion-duration-seconds`, `potion-amplifier`, `punish-cooldown-seconds`, `cancel-message`, the `kick-message` / `potion-message` / `warn-message` templates (`%word%`, `%effect%`, `%seconds%`), plus the `words` and `debuffs` lists.

Defaults: 50/50 kick or a random debuff for 60 seconds (Blindness, Nausea, Slowness, Weakness, Mining Fatigue, Hunger, Darkness, Levitation, Poison, Unluck; no Wither since it can kill). 41 words are banned by default, see `config.yml`. Matching is case-insensitive with word boundaries, so `67` fires on "67!" but not "670", and plurals/possessives count ("sigmas", "diddy's"). "goon" does not catch "gooning"; add each form you want.

One catch: banning the number 67 means any standalone "67" in chat triggers it, "I need 67 diamonds" included. Run `/brainrot remove 67` if that is too aggressive.

## Build

```bash
./gradlew build                          # needs internet (Spigot API 26.3)
./build.sh /path/to/spigot-api.jar       # offline alternative
```
