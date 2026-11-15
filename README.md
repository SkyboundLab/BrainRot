# BrainRot

Say a banned brainrot word and the message never reaches chat. The player gets kicked or hit with a random debuff. Works on Paper, Purpur and Spigot 26.3 with Java 21 or newer.

## Install

Put `BrainRot-1.0.0.jar` in `plugins/` and restart the server.

## Commands

Alias `/br`. All commands need `brainrot.admin`, which ops have by default. Changes apply live and are saved to `config.yml`.

| Command | What it does |
|---|---|
| `/brainrot toggle` | Turn the plugin on or off and save the choice |
| `/brainrot on` | Turn it on |
| `/brainrot off` | Turn it off |
| `/brainrot reload` | Re-read `config.yml` |
| `/brainrot status` | Show whether it is on, the mode, the words and the duration |
| `/brainrot add <word>` | Ban a word |
| `/brainrot remove <word>` | Unban a word |
| `/brainrot list` | List the banned words |
| `/brainrot mode <kick\|potion\|random>` | Pick the punishment |
| `/brainrot chance <0-100>` | Set the kick chance in random mode (50 by default) |
| `/brainrot duration <seconds>` | Set the debuff length (60 by default) |

## Permissions

- `brainrot.admin` (op by default): use `/brainrot`.
- `brainrot.bypass` (nobody by default): immune to the punishment.

## Config

`plugins/BrainRot/config.yml` holds `enabled`, `punishment-mode`, `kick-chance`, `potion-duration-seconds`, `potion-amplifier`, `punish-cooldown-seconds` and `cancel-message`. It also holds the `kick-message`, `potion-message` and `warn-message` templates, which take `%word%`, `%effect%` and `%seconds%`, plus the `words` and `debuffs` lists.

The defaults kick half the time and give a random debuff for 60 seconds the other half. The debuffs are Blindness, Nausea, Slowness, Weakness, Mining Fatigue, Hunger, Darkness, Levitation, Poison and Unluck. Wither is left out because it can kill.

The config bans 41 words. Matching ignores case and respects word boundaries, so `67` fires on "67!" but not on "670". Plurals and possessives count, so "sigmas" and "diddy's" match. "goon" does not catch "gooning", so add every form you want.

Banning the number 67 means any standalone "67" triggers it, "I need 67 diamonds" included. Run `/brainrot remove 67` if that is too aggressive.

## Build

```bash
./gradlew build                          # needs internet (Spigot API 26.3)
./build.sh /path/to/spigot-api.jar       # offline alternative
```
