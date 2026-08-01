package com.floodguard.commands;

import com.floodguard.config.FloodGuardConfig;
import com.floodguard.gui.GuiManager;
import com.floodguard.manager.AnalyticsManager;
import com.floodguard.manager.IncidentManager;
import com.floodguard.rollback.RollbackManager;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

/** Handles staff-facing Flood Guard administration commands. */
public final class FloodGuardCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUBCOMMANDS = List.of("help", "dashboard", "incidents", "inspect", "rollback", "stop", "resume", "ignore", "history", "stats", "performance", "diagnostics", "export", "reload", "version");
    private final JavaPlugin plugin;
    private final IncidentManager incidents;
    private final RollbackManager rollbacks;
    private final AnalyticsManager analytics;
    private final GuiManager gui;
    private final FloodGuardConfig config;

    public FloodGuardCommand(JavaPlugin plugin, IncidentManager incidents, RollbackManager rollbacks, AnalyticsManager analytics, GuiManager gui, FloodGuardConfig config) {
        this.plugin = plugin;
        this.incidents = incidents;
        this.rollbacks = rollbacks;
        this.analytics = analytics;
        this.gui = gui;
        this.config = config;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        if (requiresStaff(sub) && !sender.hasPermission("floodguard.staff")) {
            sender.sendMessage(config.prefix() + "You do not have permission to use Flood Guard.");
            return true;
        }
        switch (sub) {
            case "reload" -> { if (!sender.hasPermission("floodguard.reload")) { sender.sendMessage(config.prefix() + "Missing floodguard.reload."); return true; } config.reload(); sender.sendMessage(config.prefix() + "Configuration reloaded."); }
            case "stats", "performance", "diagnostics" -> sender.sendMessage(config.prefix() + "incidents=" + analytics.totalIncidents() + ", restored=" + analytics.totalBlocksRestored() + ", activeRollbacks=" + rollbacks.activeRollbacks() + ", queuedBlocks=" + rollbacks.queuedBlocks() + ", memory=" + analytics.usedMemoryBytes());
            case "incidents", "history" -> sender.sendMessage(renderIncidents());
            case "dashboard" -> gui.openDashboard(sender);
            case "version" -> sender.sendMessage(config.prefix() + plugin.getDescription().getVersion());
            default -> sender.sendMessage(config.prefix() + "/floodguard " + String.join("|", SUBCOMMANDS));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) return List.of();
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return SUBCOMMANDS.stream().filter(name -> name.startsWith(prefix)).toList();
    }

    private String renderIncidents() {
        String rendered = incidents.all().stream().limit(10).map(i -> i.id() + " " + i.threatLevel() + " " + i.world() + " " + i.x() + ',' + i.y() + ',' + i.z()).collect(Collectors.joining("\n"));
        return rendered.isBlank() ? config.prefix() + "No incidents recorded." : rendered;
    }

    private boolean requiresStaff(String sub) { return !sub.equals("help") && !sub.equals("version"); }
}
