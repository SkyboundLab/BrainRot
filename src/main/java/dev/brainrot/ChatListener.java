package dev.brainrot;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * Listens for chat. Runs async, so it only detects the word and cancels the
 * message — the actual kick / potion is scheduled on the main thread.
 */
public final class ChatListener implements Listener {

    private final BrainRotPlugin plugin;

    public ChatListener(BrainRotPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (!plugin.isEnabledNow()) {
            return;
        }
        Player player = event.getPlayer();
        if (player.hasPermission("brainrot.bypass")) {
            return;
        }
        Optional<String> match = plugin.matcher().find(event.getMessage());
        if (match.isEmpty()) {
            return;
        }
        String word = match.get();
        if (plugin.cancelMessage()) {
            event.setCancelled(true);
        }
        // Kick / potion effects must run on the main thread.
        plugin.punishAsync(player, word);
    }
}
