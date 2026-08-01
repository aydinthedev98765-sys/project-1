package com.floodguard.rollback;

import com.floodguard.config.FloodGuardConfig;
import com.floodguard.manager.AnalyticsManager;
import com.floodguard.manager.BlockSnapshot;
import com.floodguard.manager.IncidentManager;
import java.nio.charset.StandardCharsets;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.plugin.java.JavaPlugin;

/** Batched rollback queue designed to restore recorded block snapshots under a per-tick budget. */
public final class RollbackManager {
    private final JavaPlugin plugin;
    private final FloodGuardConfig config;
    private final AnalyticsManager analytics;
    private final Map<UUID, Deque<BlockSnapshot>> queues = new ConcurrentHashMap<>();
    private int taskId = -1;

    public RollbackManager(JavaPlugin plugin, FloodGuardConfig config, IncidentManager incidents, AnalyticsManager analytics) {
        this.plugin = plugin;
        this.config = config;
        this.analytics = analytics;
    }

    public int startScheduler() {
        if (taskId > 0) return taskId;
        taskId = plugin.getServer().getScheduler().scheduleSyncRepeatingTask(plugin, this::tick, 20L, 1L);
        return taskId;
    }

    public void record(Block block) {
        String key = block.getWorld().getName() + ':' + block.getChunk().getX() + ':' + block.getChunk().getZ();
        queues.computeIfAbsent(UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)), ignored -> new ConcurrentLinkedDeque<>())
            .add(new BlockSnapshot(block.getWorld().getName(), block.getX(), block.getY(), block.getZ(), block.getType()));
    }

    public int activeRollbacks() { return queues.size(); }
    public int queuedBlocks() { return queues.values().stream().mapToInt(Deque::size).sum(); }

    public void tick() {
        int budget = config.rollbackBatchSize();
        for (Deque<BlockSnapshot> queue : queues.values()) {
            while (budget-- > 0 && !queue.isEmpty()) {
                BlockSnapshot snapshot = queue.poll();
                var world = Bukkit.getWorld(snapshot.world());
                if (world != null) {
                    world.getBlockAt(snapshot.x(), snapshot.y(), snapshot.z()).setType(snapshot.material(), false);
                    analytics.addRestored(1);
                }
            }
            if (budget <= 0) break;
        }
        queues.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    public void shutdown() {
        if (taskId > 0) {
            plugin.getServer().getScheduler().cancelTask(taskId);
            taskId = -1;
        }
        queues.clear();
    }
}
