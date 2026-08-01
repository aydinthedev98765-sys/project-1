package com.floodguard.detection;

import com.floodguard.config.FloodGuardConfig;
import com.floodguard.events.FloodConfirmedEvent;
import com.floodguard.manager.AlertManager;
import com.floodguard.manager.DetectionManager;
import com.floodguard.manager.Incident;
import com.floodguard.manager.IncidentManager;
import com.floodguard.manager.MachineType;
import com.floodguard.manager.ThreatLevel;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

/** Aggregates independent detector confidence scores without synchronous world scans. */
public final class DetectionEngine implements DetectionManager {
    private final JavaPlugin plugin;
    private final FloodGuardConfig config;
    private final IncidentManager incidents;
    private final AlertManager alerts;
    private final ChunkSignalTracker tracker = new ChunkSignalTracker();
    private final List<Detector> detectors = new ArrayList<>();

    public DetectionEngine(JavaPlugin plugin, FloodGuardConfig config, IncidentManager incidents, AlertManager alerts) {
        this.plugin = plugin;
        this.config = config;
        this.incidents = incidents;
        this.alerts = alerts;
        registerDefaults();
    }

    private void registerDefaults() {
        registerDetector(new MaterialDetector("Water Flood Detector", Material.WATER, 0.46, MachineType.WATER_FLOODER));
        registerDetector(new MaterialDetector("Lava Flood Detector", Material.LAVA, 0.55, MachineType.LAVA_FLOODER));
        registerDetector(new MaterialDetector("Ice Flood Detector", Material.ICE, 0.35, MachineType.ICE_FLOODER));
        registerDetector(new MaterialDetector("Snow Flood Detector", Material.SNOW, 0.31, MachineType.UNKNOWN_MACHINE));
        registerDetector(new MaterialDetector("Powder Snow Detector", Material.POWDER_SNOW, 0.40, MachineType.UNKNOWN_MACHINE));
        registerDetector(new TriggerDetector("Piston Machine Detector", "piston", 0.42, MachineType.FLYING_MACHINE));
        registerDetector(new TriggerDetector("Dispenser Analyzer", "dispenser", 0.45, MachineType.DISPENSER_FLOODER));
        registerDetector(new TriggerDetector("Observer Clock Detector", "observer", 0.38, MachineType.UNKNOWN_MACHINE));
    }

    public boolean inspect(Location location, Material material, String trigger) {
        if (!config.worldEnabled(location.getWorld())) return false;
        int burst = tracker.increment(location, trigger);
        DetectionContext ctx = new DetectionContext(location, material, trigger, Instant.now(), burst);
        List<DetectionResult> hits = detectors.stream()
            .filter(detector -> detector.observes(material))
            .map(detector -> detector.analyze(ctx))
            .filter(result -> result.confidence() > 0)
            .toList();
        double combined = combineConfidence(hits, burst, trigger);
        if (combined >= config.confirmationConfidence()) {
            Incident incident = incidents.open(location, combined, escalate(hits, burst), hits);
            plugin.getServer().getPluginManager().callEvent(new FloodConfirmedEvent(incident));
            alerts.confirmed(incident);
            return true;
        }
        return false;
    }

    public void cleanup() { tracker.cleanup(); }

    private double combineConfidence(List<DetectionResult> hits, int burst, String trigger) {
        double independent = 1.0 - hits.stream().mapToDouble(result -> 1.0 - result.confidence()).reduce(1.0, (a, b) -> a * b);
        double burstBonus = trigger.equals("fluid") ? Math.min(0.28, burst / (double) config.fluidBurstThreshold() * 0.28) : Math.min(0.24, burst / (double) config.machineBurstThreshold() * 0.24);
        return Math.min(1.0, independent + burstBonus);
    }

    private ThreatLevel escalate(List<DetectionResult> hits, int burst) {
        double max = hits.stream().mapToDouble(DetectionResult::confidence).max().orElse(0.0) + Math.min(0.30, burst * 0.01);
        if (max > 0.90) return ThreatLevel.EMERGENCY;
        if (max > 0.75) return ThreatLevel.CRITICAL;
        if (max > 0.60) return ThreatLevel.HIGH;
        if (max > 0.45) return ThreatLevel.MEDIUM;
        return ThreatLevel.LOW;
    }

    @Override public void registerDetector(Detector detector) { detectors.add(Objects.requireNonNull(detector)); }
    @Override public List<Detector> detectors() { return Collections.unmodifiableList(detectors); }
}
