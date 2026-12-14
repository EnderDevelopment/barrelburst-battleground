package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private SoldierManager soldierManager;
    private WeaponManager weaponManager;

    @Override
    public void onEnable() {
        soldierManager = new SoldierManager(this);
        weaponManager = new WeaponManager(this);

        GunListener listener = new GunListener(soldierManager, weaponManager);
        Bukkit.getPluginManager().registerEvents(listener, this);

        CommandExecutor handler = new CommandHandler(soldierManager, weaponManager);
        if (getCommand("asker") != null) {
            getCommand("asker").setExecutor(handler);
        }
        if (getCommand("silah") != null) {
            getCommand("silah").setExecutor(handler);
        }

        soldierManager.start();
        getLogger().info("Soldiers plugin enabled: cheri and dusman soldiers, rifles, cannons, armor.");
    }

    @Override
    public void onDisable() {
        soldierManager.stop();
    }
}
