package com.floodguard.detection;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;

/** Maintains compact per-chunk rolling counters for burst and chunk-by-chunk attack detection. */
final class ChunkSignalTracker {
    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final Duration windowSize = Duration.ofSeconds(20);

    int increment(Location location, String trigger) {
        String key = location.getWorld().getName() + ':' + (location.getBlockX() >> 4) + ':' + (location.getBlockZ() >> 4) + ':' + trigger;
        Instant now = Instant.now();
        Window updated = windows.compute(key, (ignored, current) -> current == null || current.started.plus(windowSize).isBefore(now) ? new Window(now, 1) : current.increment());
        return updated.count;
    }

    void cleanup() {
        Instant cutoff = Instant.now().minus(windowSize.multipliedBy(2));
        windows.entrySet().removeIf(entry -> entry.getValue().started.isBefore(cutoff));
    }

    private record Window(Instant started, int count) {
        Window increment() { return new Window(started, count + 1); }
    }
}
