package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Handles /asker and /silah commands.
 */
public final class CommandHandler implements CommandExecutor {

    private final SoldierManager soldiers;
    private final WeaponManager weapons;

    public CommandHandler(SoldierManager soldiers, WeaponManager weapons) {
        this.soldiers = soldiers;
        this.weapons = weapons;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }
        if (command.getName().equalsIgnoreCase("asker")) {
            return handleSoldier(player, args);
        }
        if (command.getName().equalsIgnoreCase("silah")) {
            return handleWeapon(player, args);
        }
        return false;
    }

    private boolean handleSoldier(Player player, String[] args) {
        if (args.length < 2 || !args[0].equalsIgnoreCase("spawn")) {
            player.sendMessage(Component.text("/asker spawn <cheri|dusman> [count]", NamedTextColor.YELLOW));
            return true;
        }
        String team = args[1].toLowerCase();
        int count = 1;
        if (args.length >= 3) {
            try {
                count = Math.max(1, Math.min(20, Integer.parseInt(args[2])));
            } catch (NumberFormatException e) {
                player.sendMessage(Component.text("Invalid count.", NamedTextColor.RED));
                return true;
            }
        }
        Location loc = player.getLocation();
        int spawned = soldiers.spawnSoldiers(loc, team, count);
        if (spawned == 0) {
            player.sendMessage(Component.text("Team must be cheri or dusman.", NamedTextColor.RED));
        } else {
            player.sendMessage(Component.text("Spawned " + spawned + " " + team + " soldiers.", NamedTextColor.GREEN));
        }
        return true;
    }

    private boolean handleWeapon(Player player, String[] args) {
        if (args.length < 1) {
            player.sendMessage(Component.text("/silah <tufek|top|zirh>", NamedTextColor.YELLOW));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "tufek" -> {
                player.getInventory().addItem(weapons.rifle());
                player.sendMessage(Component.text("You got a rifle.", NamedTextColor.GREEN));
            }
            case "top" -> {
                player.getInventory().addItem(weapons.cannon());
                player.sendMessage(Component.text("You got a cannon.", NamedTextColor.GREEN));
            }
            case "zirh" -> {
                for (org.bukkit.inventory.ItemStack piece : weapons.armorKit()) {
                    player.getInventory().addItem(piece);
                }
                player.sendMessage(Component.text("You got the soldier armor kit.", NamedTextColor.GREEN));
            }
            default -> player.sendMessage(Component.text("/silah <tufek|top|zirh>", NamedTextColor.YELLOW));
        }
        return true;
    }
}
