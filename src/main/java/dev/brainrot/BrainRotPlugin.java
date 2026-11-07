package dev.brainrot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * BrainRot — kick or debuff players who say Instagram brainrot in chat.
 *
 * <p>Everything is configurable on the fly while the server is running:
 * edit {@code config.yml} and run {@code /brainrot reload}, or use the
 * in-game commands ({@code /brainrot toggle}, {@code add}, {@code remove},
 * {@code mode}, {@code chance}, {@code duration}) — no restart needed.
 * Changes made in-game are written back to {@code config.yml}.
 */
public final class BrainRotPlugin extends JavaPlugin {

    /** Debuffs that can never kill a player outright (poison stops at 1/2 heart). */
    public static final List<String> DEFAULT_DEBUFFS = List.of(
            "BLINDNESS", "NAUSEA", "SLOWNESS", "WEAKNESS", "MINING_FATIGUE",
            "HUNGER", "DARKNESS", "LEVITATION", "POISON", "UNLUCK");

    private final Random random = new Random();
    private final Map<UUID, Long> lastPunish = new ConcurrentHashMap<>();

    // Volatile snapshot of the config, rebuilt on every reload so the async
    // chat listener never reads the YAML file directly.
    private volatile boolean enabled = true;
    private volatile String mode = "random"; // kick | potion | random
    private volatile int kickChance = 50; // %, only used in "random" mode
    private volatile int potionDurationSeconds = 60;
    private volatile int potionAmplifier = 0;
    private volatile int punishCooldownSeconds = 5;
    private volatile boolean cancelMessage = true;
    private volatile List<String> words = List.of();
    private volatile List<String> debuffs = DEFAULT_DEBUFFS;
    private volatile WordMatcher matcher = new WordMatcher(List.of());
    private volatile String kickMessage = "§cBrainrot detected! You said \"%word%\" — take a break from the internet.";
    private volatile String potionMessage = "§dBrainrot detected! You said \"%word%\" — enjoy %effect% for %seconds%s.";
    private volatile String warnMessage = "§eThat word is banned here. Say it again and you'll get kicked or cursed.";

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        BrainRotCommand command = new BrainRotCommand(this);
        if (getCommand("brainrot") != null) {
            getCommand("brainrot").setExecutor(command);
            getCommand("brainrot").setTabCompleter(command);
        }
        getLogger().info("BrainRot enabled: " + words.size() + " words, mode=" + mode
                + ", enabled=" + enabled);
    }

    @Override
    public void onDisable() {
        lastPunish.clear();
    }

    // ------------------------------------------------------------------
    // Config — load / reload / live edits
    // ------------------------------------------------------------------

    /** (Re)read config.yml into the volatile snapshot. Call after reloadConfig(). */
    public synchronized void loadSettings() {
        enabled = getConfig().getBoolean("enabled", true);
        mode = getConfig().getString("punishment-mode", "random").toLowerCase(Locale.ROOT);
        if (!mode.equals("kick") && !mode.equals("potion") && !mode.equals("random")) {
            getLogger().warning("Invalid punishment-mode '" + mode + "', falling back to random");
            mode = "random";
        }
        kickChance = clamp(getConfig().getInt("kick-chance", 50), 0, 100);
        potionDurationSeconds = Math.max(1, getConfig().getInt("potion-duration-seconds", 60));
        potionAmplifier = Math.max(0, getConfig().getInt("potion-amplifier", 0));
        punishCooldownSeconds = Math.max(0, getConfig().getInt("punish-cooldown-seconds", 5));
        cancelMessage = getConfig().getBoolean("cancel-message", true);
        kickMessage = getConfig().getString("kick-message",
                "Brainrot detected! You said \"%word%\" — take a break from the internet.");
        potionMessage = getConfig().getString("potion-message",
                "Brainrot detected! You said \"%word%\" — enjoy %effect% for %seconds%s.");
        warnMessage = getConfig().getString("warn-message",
                "That word is banned here. Say it again and you'll get kicked or cursed.");
        words = List.copyOf(getConfig().getStringList("words"));
        List<String> configuredDebuffs = getConfig().getStringList("debuffs");
        debuffs = configuredDebuffs.isEmpty() ? DEFAULT_DEBUFFS : List.copyOf(configuredDebuffs);
        matcher = new WordMatcher(words);
    }

    /** Reload config.yml from disk and apply it immediately, no restart. */
    public synchronized void reloadSettings() {
        reloadConfig();
        loadSettings();
    }

    /** Set one config value, save it to disk, and apply it immediately. */
    public synchronized void setAndSave(String path, Object value) {
        getConfig().set(path, value);
        saveConfig();
        loadSettings();
    }

    /** Toggle on/off, persist it, and return the new state. */
    public synchronized boolean toggle() {
        boolean next = !enabled;
        setAndSave("enabled", next);
        return next;
    }

    public synchronized boolean setEnabledNow(boolean value) {
        setAndSave("enabled", value);
        return enabled;
    }

    public synchronized boolean addWord(String word) {
        String clean = word.trim().toLowerCase(Locale.ROOT);
        if (clean.isEmpty() || words.contains(clean)) {
            return false;
        }
        List<String> next = new ArrayList<>(words);
        next.add(clean);
        setAndSave("words", next);
        return true;
    }

    public synchronized boolean removeWord(String word) {
        String clean = word.trim().toLowerCase(Locale.ROOT);
        if (!words.contains(clean)) {
            return false;
        }
        List<String> next = new ArrayList<>(words);
        next.remove(clean);
        setAndSave("words", next);
        return true;
    }

    // ------------------------------------------------------------------
    // Getters for the listener / command (snapshot reads)
    // ------------------------------------------------------------------

    public boolean isEnabledNow() {
        return enabled;
    }

    public String mode() {
        return mode;
    }

    public int kickChance() {
        return kickChance;
    }

    public int potionDurationSeconds() {
        return potionDurationSeconds;
    }

    public int potionAmplifier() {
        return potionAmplifier;
    }

    public int punishCooldownSeconds() {
        return punishCooldownSeconds;
    }

    public boolean cancelMessage() {
        return cancelMessage;
    }

    public List<String> words() {
        return words;
    }

    public List<String> debuffs() {
        return debuffs;
    }

    public WordMatcher matcher() {
        return matcher;
    }

    // ------------------------------------------------------------------
    // Punishment — must be called on the main thread
    // ------------------------------------------------------------------

    /**
     * Punish a player for the matched word. Kicks or applies a random debuff
     * for {@link #potionDurationSeconds()} seconds, depending on the mode.
     * Returns a short description of what happened, for logging.
     */
    public String punish(Player player, String word) {
        long now = System.currentTimeMillis();
        Long last = lastPunish.get(player.getUniqueId());
        if (last != null && now - last < punishCooldownSeconds * 1000L) {
            player.sendMessage(warnMessage);
            return "cooldown (warned only)";
        }
        lastPunish.put(player.getUniqueId(), now);

        boolean kick;
        if (mode.equals("kick")) {
            kick = true;
        } else if (mode.equals("potion")) {
            kick = false;
        } else {
            kick = random.nextInt(100) < kickChance;
        }

        if (kick) {
            String message = kickMessage.replace("%word%", word);
            player.kickPlayer(message);
            return "kicked for '" + word + "'";
        }

        PotionEffectType type = pickRandomDebuff();
        int ticks = potionDurationSeconds * 20;
        player.addPotionEffect(new PotionEffect(type, ticks, potionAmplifier, false, true, true));
        String pretty = type.getName().toLowerCase(Locale.ROOT).replace('_', ' ');
        player.sendMessage(potionMessage
                .replace("%word%", word)
                .replace("%effect%", pretty)
                .replace("%seconds%", String.valueOf(potionDurationSeconds)));
        return "gave " + type.getName() + " (" + potionDurationSeconds + "s) for '" + word + "'";
    }

    private PotionEffectType pickRandomDebuff() {
        for (int attempt = 0; attempt < debuffs.size(); attempt++) {
            PotionEffectType type = PotionEffectType.getByName(
                    debuffs.get(random.nextInt(debuffs.size())).toUpperCase(Locale.ROOT));
            if (type != null) {
                return type;
            }
        }
        getLogger().log(Level.WARNING, "No valid debuffs in config, falling back to SLOWNESS");
        return PotionEffectType.SLOWNESS;
    }

    /** Schedule a punishment on the main thread (chat events are async). */
    public void punishAsync(Player player, String word) {
        Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline()) {
                return;
            }
            String result = punish(player, word);
            getLogger().info(player.getName() + " said brainrot '" + word + "': " + result);
        });
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
