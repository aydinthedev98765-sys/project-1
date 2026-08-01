package org.bukkit.plugin; import org.bukkit.event.Listener; public interface PluginManager { void registerEvents(Listener listener, Object plugin); void callEvent(org.bukkit.event.Event event); }
