package com.floodguard.events;
import com.floodguard.manager.Incident; import org.bukkit.event.Event; import org.bukkit.event.HandlerList;
/** Bukkit event emitted by Flood Guard. */
public final class FloodRollbackCompleteEvent extends Event { private static final HandlerList HANDLERS = new HandlerList(); private final Incident incident; public FloodRollbackCompleteEvent(Incident incident){this.incident=incident;} public Incident incident(){return incident;} @Override public HandlerList getHandlers(){return HANDLERS;} public static HandlerList getHandlerList(){return HANDLERS;} }
