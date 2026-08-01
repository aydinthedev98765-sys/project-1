package com.floodguard.detection;

import com.floodguard.manager.MachineProfile;
import com.floodguard.manager.MachineType;
import com.floodguard.manager.ThreatLevel;

final class TriggerDetector implements Detector {
    private final String name;
    private final String trigger;
    private final double confidence;
    private final MachineType type;

    TriggerDetector(String name, String trigger, double confidence, MachineType type) {
        this.name = name;
        this.trigger = trigger;
        this.confidence = confidence;
        this.type = type;
    }

    @Override public String name() { return name; }

    @Override
    public DetectionResult analyze(DetectionContext context) {
        if (!context.trigger().contains(trigger)) return DetectionResult.none(name);
        double burstConfidence = Math.min(0.25, context.chunkBurstCount() * 0.015);
        return new DetectionResult(name, Math.min(1.0, confidence + burstConfidence), ThreatLevel.MEDIUM,
            new MachineProfile(type, 0, 0, "UNKNOWN", 0, 0, 0, 0, 0, 0, context.chunkBurstCount()),
            Math.max(24, context.chunkBurstCount()), "Trigger matched " + trigger);
    }
}
