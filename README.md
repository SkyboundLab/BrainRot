# BrainRot

Blocks banned brainrot words in chat. Players who use them get kicked or receive a random debuff. Supports Paper, Purpur and Spigot 26.3.

## Commands

Use `/br`. Admin only. Changes save automatically and apply immediately.

| Command | Description |
|---|---|
| `toggle`, `on`, `off` | Enable or disable the plugin. |
| `reload` | Reload the config. |
| `status` | Show current settings. |
| `add <word>` | Ban a word. |
| `remove <word>` | Unban a word. |
| `list` | List banned words. |
| `mode <kick\|potion\|random>` | Set the punishment. |
| `chance <0-100>` | Set kick chance in random mode (default: 50). |
| `duration <seconds>` | Set debuff duration (default: 60). |

## Configuration

Settings are stored in `plugins/BrainRot/config.yml`, including banned words, punishments and messages.

- Starts with 41 banned words.
- Matching ignores case and respects word boundaries.
- Plurals and possessives match automatically.
- Other variations, such as `gooning`, must be added separately.
- Banning `67` also blocks phrases like "I need 67 diamonds".

The default punishment is a 50/50 chance of being kicked or receiving a random 60-second debuff:

Blindness, Nausea, Slowness, Weakness, Mining Fatigue, Hunger, Darkness, Levitation, Poison or Unluck.

Wither is excluded to prevent accidental deaths.

## Permissions

- `brainrot.admin` – Access to all commands. Ops have this by default.
- `brainrot.bypass` – Bypass punishments. Nobody has this by default.
