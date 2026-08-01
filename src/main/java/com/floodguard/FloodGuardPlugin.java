package com.floodguard;

import com.floodguard.commands.FloodGuardCommand;
import com.floodguard.config.FloodGuardConfig;
import com.floodguard.detection.DetectionEngine;
import com.floodguard.gui.GuiManager;
import com.floodguard.listeners.EnvironmentListener;
import com.floodguard.logging.AuditLogger;
import com.floodguard.manager.*;
import com.floodguard.rollback.RollbackManager;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.Objects;

/** Main Paper plugin entrypoint for Flood Guard. */
public final class FloodGuardPlugin extends JavaPlugin {
    private FloodGuardConfig settings; private IncidentManager incidents; private DetectionEngine detection;
    private RollbackManager rollbacks; private AnalyticsManager analytics; private AlertManager alerts; private AuditLogger auditLogger; private GuiManager gui;
    @Override public void onEnable() {
        saveDefaultConfig(); saveResource("lang/en_us.yml", false); saveResource("database/schema.sql", false);
        settings = new FloodGuardConfig(this); auditLogger = new AuditLogger(this, settings); analytics = new AnalyticsManager();
        incidents = new IncidentManager(this, analytics, auditLogger); alerts = new AlertManager(this, settings); rollbacks = new RollbackManager(this, settings, incidents, analytics);
        detection = new DetectionEngine(this, settings, incidents, alerts); gui = new GuiManager(this, incidents, rollbacks, analytics);
        getServer().getPluginManager().registerEvents(new EnvironmentListener(detection, rollbacks), this);
        Objects.requireNonNull(getCommand("floodguard")).setExecutor(new FloodGuardCommand(this, incidents, rollbacks, analytics, gui, settings));
        getLogger().info("Flood Guard enabled with " + detection.detectors().size() + " detectors.");
    }
    @Override public void onDisable() { if (rollbacks != null) rollbacks.shutdown(); if (auditLogger != null) auditLogger.close(); }
    public IncidentManager incidents(){return incidents;} public RollbackManager rollbacks(){return rollbacks;} public DetectionEngine detection(){return detection;} public AnalyticsManager analytics(){return analytics;}
}
