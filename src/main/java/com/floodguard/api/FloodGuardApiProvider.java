package com.floodguard.api;

import com.floodguard.detection.Detector;
import com.floodguard.detection.DetectionEngine;
import com.floodguard.manager.AnalyticsManager;
import com.floodguard.manager.DetectionManager;
import com.floodguard.manager.IncidentManager;
import com.floodguard.rollback.RollbackManager;
import java.util.Objects;

/** Immutable implementation registered with Bukkit's services manager. */
public final class FloodGuardApiProvider implements FloodGuardApi {
    private final IncidentManager incidents;
    private final RollbackManager rollbacks;
    private final DetectionEngine detection;
    private final AnalyticsManager analytics;

    public FloodGuardApiProvider(IncidentManager incidents, RollbackManager rollbacks, DetectionEngine detection, AnalyticsManager analytics) {
        this.incidents = Objects.requireNonNull(incidents);
        this.rollbacks = Objects.requireNonNull(rollbacks);
        this.detection = Objects.requireNonNull(detection);
        this.analytics = Objects.requireNonNull(analytics);
    }

    @Override public IncidentManager incidents() { return incidents; }
    @Override public RollbackManager rollbacks() { return rollbacks; }
    @Override public DetectionManager detection() { return detection; }
    @Override public AnalyticsManager analytics() { return analytics; }
    @Override public void registerDetector(Detector detector) { detection.registerDetector(detector); }
}
