package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/**
 * Creates the gunpowder weapons and armor kit items.
 */
public final class WeaponManager {

    private final NamespacedKey rifleKey;
    private final NamespacedKey cannonKey;

    public WeaponManager(Main plugin) {
        this.rifleKey = new NamespacedKey(plugin, "rifle");
        this.cannonKey = new NamespacedKey(plugin, "cannon");
    }

    public NamespacedKey rifleKey() {
        return rifleKey;
    }

    public NamespacedKey cannonKey() {
        return cannonKey;
    }

    public boolean isRifle(ItemStack item) {
        return hasTag(item, rifleKey);
    }

    public boolean isCannon(ItemStack item) {
        return hasTag(item, cannonKey);
    }

    private boolean hasTag(ItemStack item, NamespacedKey key) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        return pdc.has(key, PersistentDataType.BYTE);
    }

    public ItemStack rifle() {
        ItemStack item = new ItemStack(Material.WOODEN_HOE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Tüfek", NamedTextColor.GOLD));
            meta.getPersistentDataContainer().set(rifleKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack cannon() {
        ItemStack item = new ItemStack(Material.IRON_HOE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Savaş Topu", NamedTextColor.RED));
            meta.getPersistentDataContainer().set(cannonKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack[] armorKit() {
        return new ItemStack[]{helmet(), chestplate(), leggings(), boots()};
    }

    private ItemStack helmet() {
        return armored(Material.IRON_HELMET, "Asker Miğferi");
    }

    private ItemStack chestplate() {
        return armored(Material.IRON_CHESTPLATE, "Asker Göğüslüğü");
    }

    private ItemStack leggings() {
        return armored(Material.IRON_LEGGINGS, "Asker Pantolonu");
    }

    private ItemStack boots() {
        return armored(Material.IRON_BOOTS, "Asker Çizmesi");
    }

    private ItemStack armored(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name, NamedTextColor.AQUA));
            meta.setUnbreakable(true);
            item.setItemMeta(meta);
        }
        return item;
    }
}
