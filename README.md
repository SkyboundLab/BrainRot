# BrainRot

Bans brainrot words in chat. Say one and the message never lands, and the player gets kicked or hit with a random debuff. Paper, Purpur and Spigot 26.3.

## Commands

`/br`, admin only. Changes apply live and save to `config.yml`.

| Command | What it does |
|---|---|
| `toggle` | Turn the plugin on or off |
| `on` / `off` | Same, explicit |
| `reload` | Re-read `config.yml` |
| `status` | On or off, mode, words, duration |
| `add <word>` | Ban a word |
| `remove <word>` | Unban a word |
| `list` | The banned words |
| `mode <kick\|potion\|random>` | Pick the punishment |
| `chance <0-100>` | Kick chance in random mode, 50 by default |
| `duration <seconds>` | Debuff length, 60 by default |

## Config

`plugins/BrainRot/config.yml` sets the mode, kick chance, debuff length and strength, cooldown, message templates, and the `words` and `debuffs` lists.

It bans 41 words by default. Matching ignores case and respects word boundaries, so `67` catches "67!" but not "670", and "sigmas" hits too. "goon" does not catch "gooning", so list every form you want. Banning 67 also catches "I need 67 diamonds"; run `/brainrot remove 67` to drop it.

The default punishment is a 50/50 kick or a random debuff for 60 seconds: Blindness, Nausea, Slowness, Weakness, Mining Fatigue, Hunger, Darkness, Levitation, Poison or Unluck. Wither is left out because it can kill.

`brainrot.admin` covers the commands, which ops have by default. `brainrot.bypass` skips the punishment and goes to nobody by default.
