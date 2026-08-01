package com.floodguard.detection;

import java.time.Instant;
import org.bukkit.Location;
import org.bukkit.Material;

public record DetectionContext(Location location, Material material, String trigger, Instant timestamp, int chunkBurstCount) {}
