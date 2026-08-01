package org.bukkit;
public class Location { private final World world; private final int x,y,z; public Location(World world,int x,int y,int z){this.world=world;this.x=x;this.y=y;this.z=z;} public World getWorld(){return world;} public int getBlockX(){return x;} public int getBlockY(){return y;} public int getBlockZ(){return z;} }
