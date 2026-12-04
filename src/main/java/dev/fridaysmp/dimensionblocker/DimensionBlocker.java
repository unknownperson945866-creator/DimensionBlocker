package dev.fridaysmp.dimensionblocker;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public final class DimensionBlocker extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("DimensionBlocker enabled. Blocked worlds: "
                + getConfig().getStringList("blocked-worlds").size()
                + ", blocked environments: "
                + getConfig().getStringList("blocked-environments").size());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("dimensionblocker.admin")) {
            sender.sendMessage(message("no-permission"));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(message("reloaded"));
            return true;
        }
        sender.sendMessage(color("&eUsage: /" + label + " reload"));
        return true;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Location destination = event.getTo();
        if (destination == null || !isBlocked(destination.getWorld())) return;

        Player player = event.getPlayer();
        if (player.hasPermission("dimensionblocker.bypass")) return;

        event.setCancelled(true);
        player.sendMessage(message("blocked"));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        World destination = event.getTo() == null ? null : event.getTo().getWorld();
        if (destination == null || !isBlocked(destination)) return;

        Player player = event.getPlayer();
        if (player.hasPermission("dimensionblocker.bypass")) return;

        event.setCancelled(true);
        player.sendMessage(message("blocked"));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityPortal(EntityPortalEvent event) {
        Location destination = event.getTo();
        if (destination == null || !isBlocked(destination.getWorld())) return;

        Entity entity = event.getEntity();
        if (entity instanceof Player player && player.hasPermission("dimensionblocker.bypass")) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!isBlocked(player.getWorld()) || player.hasPermission("dimensionblocker.bypass")) return;

        Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline() || !isBlocked(player.getWorld())) return;
            Location safe = fallbackLocation();
            if (safe == null) {
                player.sendMessage(message("no-fallback"));
                return;
            }
            player.teleport(safe);
            player.sendMessage(message("blocked"));
        });
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("dimensionblocker.bypass")) return;
        if (!isBlocked(event.getRespawnLocation().getWorld())) return;

        Location safe = fallbackLocation();
        if (safe != null) event.setRespawnLocation(safe);
        else player.sendMessage(message("no-fallback"));
    }

    private boolean isBlocked(World world) {
        if (world == null) return false;

        List<String> blockedWorlds = getConfig().getStringList("blocked-worlds");
        String worldName = world.getName();
        String worldKey = world.getKey().toString();

        for (String entry : blockedWorlds) {
            if (entry.equalsIgnoreCase(worldName) || entry.equalsIgnoreCase(worldKey)) return true;
        }

        String environment = world.getEnvironment().name();
        for (String entry : getConfig().getStringList("blocked-environments")) {
            if (entry.equalsIgnoreCase(environment)) return true;
        }
        return false;
    }

    private Location fallbackLocation() {
        String configured = getConfig().getString("fallback-world", "world");
        World preferred = configured == null || configured.isBlank() ? null : Bukkit.getWorld(configured);
        if (preferred != null && !isBlocked(preferred)) return preferred.getSpawnLocation();

        for (World world : Bukkit.getWorlds()) {
            if (!isBlocked(world)) return world.getSpawnLocation();
        }
        return null;
    }

    private String message(String path) {
        return color(getConfig().getString("messages." + path, "&c" + path));
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
