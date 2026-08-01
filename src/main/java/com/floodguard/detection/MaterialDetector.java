package com.floodguard.detection;

import com.floodguard.manager.MachineProfile;
import com.floodguard.manager.MachineType;
import com.floodguard.manager.ThreatLevel;
import org.bukkit.Material;

final class MaterialDetector implements Detector {
    private final String name;
    private final Material material;
    private final double confidence;
    private final MachineType type;

    MaterialDetector(String name, Material material, double confidence, MachineType type) {
        this.name = name;
        this.material = material;
        this.confidence = confidence;
        this.type = type;
    }

    @Override public String name() { return name; }
    @Override public boolean observes(Material observed) { return observed == material; }

    @Override
    public DetectionResult analyze(DetectionContext context) {
        double burstConfidence = Math.min(0.22, context.chunkBurstCount() * 0.01);
        return new DetectionResult(name, Math.min(1.0, confidence + burstConfidence), ThreatLevel.MEDIUM,
            new MachineProfile(type, 0, 0, "UNKNOWN", 0, 0, 0, 0, 0, 0, context.chunkBurstCount()),
            Math.max(32, context.chunkBurstCount()), "Observed suspicious " + material + " activity");
    }
}
