package com.enderdevelopment.plugin;

import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles rifle shooting, cannon firing, friendly-fire protection and soldier deaths.
 */
public final class GunListener implements Listener {

    private static final double RIFLE_DAMAGE = 6.0;
    private static final double RIFLE_RANGE = 30.0;
    private static final long RIFLE_COOLDOWN_MS = 800L;
    private static final float CANNON_EXPLOSION_POWER = 4.0f;

    private final SoldierManager soldiers;
    private final WeaponManager weapons;
    private final Map<UUID, Long> rifleCooldown = new HashMap<>();

    public GunListener(SoldierManager soldiers, WeaponManager weapons) {
        this.soldiers = soldiers;
        this.weapons = weapons;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        ItemStack item = event.getItem();
        Player player = event.getPlayer();
        if (weapons.isRifle(item)) {
            event.setCancelled(true);
            fireRifle(player);
        } else if (weapons.isCannon(item)) {
            event.setCancelled(true);
            fireCannon(player);
        }
    }

    private void fireRifle(Player player) {
        long now = System.currentTimeMillis();
        Long last = rifleCooldown.get(player.getUniqueId());
        if (last != null && now - last < RIFLE_COOLDOWN_MS) {
            return;
        }
        rifleCooldown.put(player.getUniqueId(), now);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1.0f, 0.9f);
        player.getWorld().spawnParticle(org.bukkit.Particle.SMOKE, player.getEyeLocation(), 6, 0.1, 0.1, 0.1, 0.02);
        Entity target = player.getTargetEntity((int) RIFLE_RANGE);
        if (target instanceof LivingEntity living && !living.getUniqueId().equals(player.getUniqueId())) {
            living.damage(RIFLE_DAMAGE, player);
        }
    }

    private void fireCannon(Player player) {
        LargeFireball ball = player.launchProjectile(LargeFireball.class);
        ball.setYield(CANNON_EXPLOSION_POWER);
        ball.setIsIncendiary(false);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GHAST_SHOOT, 1.2f, 0.6f);
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        String victimTeam = soldiers.teamOf(event.getEntity());
        String attackerTeam = soldiers.teamOf(event.getDamager());
        if (victimTeam != null && attackerTeam != null && victimTeam.equals(attackerTeam)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        soldiers.handleDeath(event.getEntity().getUniqueId());
    }
}
