package org.bukkit.plugin; public interface ServicesManager { <T> T load(Class<T> service); <T> void register(Class<T> service, T provider, Object plugin, ServicePriority priority); }
