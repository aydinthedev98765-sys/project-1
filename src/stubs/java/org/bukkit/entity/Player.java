package org.bukkit.entity; import org.bukkit.command.CommandSender; import org.bukkit.inventory.Inventory; public interface Player extends CommandSender { void openInventory(Inventory inventory); }
