package com.floodguard.listeners;

import com.floodguard.config.FloodGuardConfig;
import com.floodguard.detection.DetectionEngine;
import com.floodguard.rollback.RollbackManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;

/** Captures high-signal environment events and applies lightweight containment when confidence is high. */
public final class EnvironmentListener implements Listener {
    private final FloodGuardConfig config;
    private final DetectionEngine detection;
    private final RollbackManager rollback;

    public EnvironmentListener(FloodGuardConfig config, DetectionEngine detection, RollbackManager rollback) {
        this.config = config;
        this.detection = detection;
        this.rollback = rollback;
    }

    @EventHandler(ignoreCancelled = true)
    public void onFluid(BlockFromToEvent event) {
        boolean confirmed = detection.inspect(event.getToBlock().getLocation(), event.getBlock().getType(), "fluid");
        if (confirmed && config.containmentFluid()) {
            rollback.record(event.getToBlock());
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPiston(BlockPistonExtendEvent event) {
        boolean confirmed = detection.inspect(event.getBlock().getLocation(), event.getBlock().getType(), "piston");
        if (confirmed && config.containmentPistons()) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDispense(BlockDispenseEvent event) {
        boolean confirmed = detection.inspect(event.getBlock().getLocation(), event.getItem().getType(), "dispenser");
        if (confirmed && config.containmentDispensers()) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onForm(BlockFormEvent event) {
        rollback.record(event.getBlock());
        detection.inspect(event.getBlock().getLocation(), event.getNewState().getType(), "form");
    }
}
