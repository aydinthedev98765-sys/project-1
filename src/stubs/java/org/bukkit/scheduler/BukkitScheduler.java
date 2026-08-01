package org.bukkit.scheduler; public interface BukkitScheduler { int scheduleSyncRepeatingTask(Object plugin, Runnable task, long delay, long period); void cancelTask(int taskId); }
