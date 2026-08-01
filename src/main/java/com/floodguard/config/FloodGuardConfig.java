package com.floodguard.config;

import java.util.List;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/** Typed configuration facade with safe defaults and validation-friendly accessors. */
public final class FloodGuardConfig {
    private final JavaPlugin plugin;

    public FloodGuardConfig(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() { plugin.reloadConfig(); }
    private FileConfiguration c() { return plugin.getConfig(); }

    public double confirmationConfidence() { return bounded(c().getDouble("detection.confirmation-confidence", 0.82), 0.0, 1.0); }
    public int fluidBurstThreshold() { return Math.max(1, c().getInt("detection.fluid-burst-threshold", 24)); }
    public int machineBurstThreshold() { return Math.max(1, c().getInt("detection.machine-burst-threshold", 12)); }
    public int rollbackBatchSize() { return Math.max(1, c().getInt("rollback.batch-size", 128)); }
    public boolean containmentFluid() { return c().getBoolean("containment.cancel-fluid-spread", true); }
    public boolean containmentPistons() { return c().getBoolean("containment.disable-pistons", true); }
    public boolean containmentDispensers() { return c().getBoolean("containment.disable-dispensers", true); }
    public boolean worldEnabled(World world) {
        if (world == null) return false;
        List<String> worlds = c().getStringList("enabled-worlds");
        return worlds.isEmpty() || worlds.contains(world.getName());
    }
    public String prefix() { return c().getString("messages.prefix", "§b[FloodGuard]§r "); }

    private static double bounded(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
