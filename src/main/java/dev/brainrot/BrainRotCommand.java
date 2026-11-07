package dev.brainrot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

/**
 * /brainrot — configure everything on the fly, no restart.
 *
 * <ul>
 *   <li>/brainrot toggle — turn the whole plugin on/off (saved to config.yml)</li>
 *   <li>/brainrot on | off</li>
 *   <li>/brainrot reload — re-read config.yml from disk</li>
 *   <li>/brainrot status — show enabled / mode / words / duration</li>
 *   <li>/brainrot add &lt;word&gt; / remove &lt;word&gt; / list — edit the word list live</li>
 *   <li>/brainrot mode &lt;kick|potion|random&gt; — punishment mode, live</li>
 *   <li>/brainrot chance &lt;0-100&gt; — kick % when mode is random, live</li>
 *   <li>/brainrot duration &lt;seconds&gt; — debuff length, live</li>
 * </ul>
 * Every live change is written back to config.yml, so it survives restarts.
 */
public final class BrainRotCommand implements CommandExecutor, TabCompleter {

    private final BrainRotPlugin plugin;

    public BrainRotCommand(BrainRotPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("brainrot.admin")) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return true;
        }
        if (args.length == 0) {
            return usage(sender, label);
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "toggle" -> {
                boolean next = plugin.toggle();
                sender.sendMessage(next
                        ? "§aBrainRot is now §lON§a. Say a brainrot word and find out."
                        : "§eBrainRot is now §lOFF§e. Brainrot is (temporarily) legal.");
            }
            case "on" -> {
                plugin.setEnabledNow(true);
                sender.sendMessage("§aBrainRot is now §lON§a.");
            }
            case "off" -> {
                plugin.setEnabledNow(false);
                sender.sendMessage("§eBrainRot is now §lOFF§e.");
            }
            case "reload" -> {
                plugin.reloadSettings();
                sender.sendMessage("§aBrainRot config reloaded. Enabled: " + plugin.isEnabledNow()
                        + ", mode: " + plugin.mode() + ", words: " + plugin.words().size());
            }
            case "status" -> {
                sender.sendMessage("§d— BrainRot status —");
                sender.sendMessage("§7Enabled: " + (plugin.isEnabledNow() ? "§aON" : "§cOFF"));
                sender.sendMessage("§7Mode: §f" + plugin.mode()
                        + (plugin.mode().equals("random") ? " (kick chance " + plugin.kickChance() + "%)" : ""));
                sender.sendMessage("§7Potion: §f" + plugin.potionDurationSeconds() + "s, amplifier "
                        + plugin.potionAmplifier());
                sender.sendMessage("§7Cooldown: §f" + plugin.punishCooldownSeconds() + "s");
                sender.sendMessage("§7Words (" + plugin.words().size() + "): §f"
                        + String.join(", ", plugin.words()));
                sender.sendMessage("§7Debuffs: §f" + String.join(", ", plugin.debuffs()));
            }
            case "add" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /" + label + " add <word>");
                    return true;
                }
                String word = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length))
                        .trim().toLowerCase(Locale.ROOT);
                sender.sendMessage(plugin.addWord(word)
                        ? "§aAdded \"" + word + "\" to the banned words."
                        : "§e\"" + word + "\" is already banned (or empty).");
            }
            case "remove" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /" + label + " remove <word>");
                    return true;
                }
                String word = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length))
                        .trim().toLowerCase(Locale.ROOT);
                sender.sendMessage(plugin.removeWord(word)
                        ? "§aRemoved \"" + word + "\" from the banned words."
                        : "§e\"" + word + "\" wasn't in the list.");
            }
            case "list" -> sender.sendMessage("§7Banned words (" + plugin.words().size() + "): §f"
                    + String.join(", ", plugin.words()));
            case "mode" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /" + label + " mode <kick|potion|random>");
                    return true;
                }
                String mode = args[1].toLowerCase(Locale.ROOT);
                if (!mode.equals("kick") && !mode.equals("potion") && !mode.equals("random")) {
                    sender.sendMessage("§cMode must be kick, potion or random.");
                    return true;
                }
                plugin.setAndSave("punishment-mode", mode);
                sender.sendMessage("§aPunishment mode is now §f" + mode + "§a.");
            }
            case "chance" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /" + label + " chance <0-100>");
                    return true;
                }
                try {
                    int chance = Integer.parseInt(args[1]);
                    if (chance < 0 || chance > 100) {
                        throw new NumberFormatException();
                    }
                    plugin.setAndSave("kick-chance", chance);
                    sender.sendMessage("§aKick chance (random mode) is now §f" + chance + "%§a.");
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cChance must be a number from 0 to 100.");
                }
            }
            case "duration" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /" + label + " duration <seconds>");
                    return true;
                }
                try {
                    int seconds = Integer.parseInt(args[1]);
                    if (seconds < 1 || seconds > 3600) {
                        throw new NumberFormatException();
                    }
                    plugin.setAndSave("potion-duration-seconds", seconds);
                    sender.sendMessage("§aDebuff duration is now §f" + seconds + "s§a.");
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cDuration must be a number from 1 to 3600 seconds.");
                }
            }
            default -> {
                return usage(sender, label);
            }
        }
        return true;
    }

    private boolean usage(CommandSender sender, String label) {
        sender.sendMessage("§d— BrainRot —");
        sender.sendMessage("§7/" + label + " toggle §8— turn on/off, saved");
        sender.sendMessage("§7/" + label + " on | off");
        sender.sendMessage("§7/" + label + " reload §8— re-read config.yml");
        sender.sendMessage("§7/" + label + " status");
        sender.sendMessage("§7/" + label + " add <word> §8— ban a word live");
        sender.sendMessage("§7/" + label + " remove <word>");
        sender.sendMessage("§7/" + label + " list");
        sender.sendMessage("§7/" + label + " mode <kick|potion|random>");
        sender.sendMessage("§7/" + label + " chance <0-100> §8— kick % in random mode");
        sender.sendMessage("§7/" + label + " duration <seconds> §8— debuff length");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("brainrot.admin")) {
            return List.of();
        }
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return List.of("toggle", "on", "off", "reload", "status", "add", "remove",
                    "list", "mode", "chance", "duration").stream()
                    .filter(s -> s.startsWith(prefix)).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("mode")) {
            return List.of("kick", "potion", "random").stream()
                    .filter(s -> s.startsWith(args[1].toLowerCase(Locale.ROOT))).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("remove")) {
            String prefix = args[1].toLowerCase(Locale.ROOT);
            return plugin.words().stream().filter(w -> w.startsWith(prefix)).toList();
        }
        return List.of();
    }
}
