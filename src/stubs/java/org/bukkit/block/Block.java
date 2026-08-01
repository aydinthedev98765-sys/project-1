package org.bukkit.block;
import org.bukkit.*;
public interface Block { World getWorld(); int getX(); int getY(); int getZ(); Material getType(); Chunk getChunk(); Location getLocation(); void setType(Material material, boolean applyPhysics); }
