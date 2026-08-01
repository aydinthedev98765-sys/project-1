package com.floodguard.api;
import com.floodguard.detection.Detector; import com.floodguard.manager.*; import com.floodguard.rollback.RollbackManager;
/** Public service interface exposed to other plugins through Bukkit services. */
public interface FloodGuardApi { IncidentManager incidents(); RollbackManager rollbacks(); DetectionManager detection(); AnalyticsManager analytics(); void registerDetector(Detector detector); }
