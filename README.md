# BrainRot

Bans brainrot words in chat. A banned word never gets through, and the player gets kicked or hit with a random debuff. Paper, Purpur and Spigot 26.3.

## Commands

`/br`, admin only. Changes apply live and save to `config.yml`.

| Command | What it does |
|---|---|
| `toggle`, `on`, `off` | Turn the plugin on or off |
| `reload` | Re-read `config.yml` |
| `status` | Show the current settings |
| `add <word>` | Ban a word |
| `remove <word>` | Unban a word |
| `list` | List the banned words |
| `mode <kick\|potion\|random>` | Pick the punishment |
| `chance <0-100>` | Set the kick chance in random mode, 50 by default |
| `duration <seconds>` | Set the debuff length, 60 by default |

## Config

`plugins/BrainRot/config.yml` holds the mode, the messages, the banned `words` and the `debuffs`.

It bans 41 words by default. Matching ignores case and respects word boundaries, so `67` catches "67!" but not "670". Plurals and possessives match on their own, so "sigmas" and "diddy's" work. "goon" does not catch "gooning", so list every form you want. Banning 67 also catches "I need 67 diamonds"; run `/brainrot remove 67` to drop it.

The default punishment is a 50/50 kick or a random debuff for 60 seconds: Blindness, Nausea, Slowness, Weakness, Mining Fatigue, Hunger, Darkness, Levitation, Poison or Unluck. Wither is left out because it can kill.

`brainrot.admin` covers the commands, and ops have it by default. `brainrot.bypass` skips the punishment, and no one has it by default.
