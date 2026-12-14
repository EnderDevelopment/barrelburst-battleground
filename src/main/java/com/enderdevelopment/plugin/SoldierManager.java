package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Spawns and manages soldiers of two teams (cheri = friendly, dusman = enemy).
 * Soldiers automatically target and shoot enemies they can see.
 */
public final class SoldierManager {

    public static final String TEAM_CHERI = "cheri";
    public static final String TEAM_DUSMAN = "dusman";

    private static final double SIGHT_RANGE = 25.0;
    private static final double SHOOT_MIN_RANGE = 5.0;
    private static final double SHOOT_MAX_RANGE = 22.0;
    private static final long SHOOT_COOLDOWN_TICKS = 30L;
    private static final double SOLDIER_SHOT_DAMAGE = 4.0;

    private final Main plugin;
    private final NamespacedKey teamKey;
    private final Map<UUID, String> soldiers = new HashMap<>();
    private final Map<UUID, Long> fireCooldown = new HashMap<>();
    private BukkitTask task;

    public SoldierManager(Main plugin) {
        this.plugin = plugin;
        this.teamKey = new NamespacedKey(plugin, "soldier_team");
    }

    public NamespacedKey teamKey() {
        return teamKey;
    }

    public void start() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tickSoldiers, 20L, 10L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }
    }

    public String teamOf(Entity entity) {
        if (entity == null) {
            return null;
        }
        return entity.getPersistentDataContainer().get(teamKey, PersistentDataType.STRING);
    }

    public boolean isSoldier(Entity entity) {
        return teamOf(entity) != null;
    }

    public int spawnSoldiers(Location location, String team, int count) {
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            if (spawnOne(location, team)) {
                spawned++;
            }
        }
        return spawned;
    }

    private boolean spawnOne(Location location, String team) {
        if (!TEAM_CHERI.equals(team) && !TEAM_DUSMAN.equals(team)) {
            return false;
        }
        Zombie zombie = location.getWorld().spawn(location, Zombie.class, z -> {
            z.setCustomName(team.equals(TEAM_CHERI) ? "Cheri Asker" : "Düşman Asker");
            z.setCustomNameVisible(true);
            z.setShouldBurnInDay(false);
            z.setRemoveWhenFarAway(false);
            z.getPersistentDataContainer().set(teamKey, PersistentDataType.STRING, team);
            org.bukkit.inventory.EntityEquipment equipment = z.getEquipment();
            if (equipment != null) {
                equipment.setHelmet(new ItemStack(Material.IRON_HELMET));
                equipment.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
                equipment.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
                equipment.setBoots(new ItemStack(Material.IRON_BOOTS));
                equipment.setItemInMainHand(new ItemStack(Material.WOODEN_HOE));
                equipment.setHelmetDropChance(0.0f);
                equipment.setChestplateDropChance(0.0f);
                equipment.setLeggingsDropChance(0.0f);
                equipment.setBootsDropChance(0.0f);
            }
        });
        soldiers.put(zombie.getUniqueId(), team);
        return true;
    }

    private void tickSoldiers() {
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, String> entry : soldiers.entrySet()) {
            Entity entity = Bukkit.getEntity(entry.getKey());
            if (!(entity instanceof Mob mob) || mob.isDead()) {
                continue;
            }
            String team = entry.getValue();
            LivingEntity target = findTarget(mob, team);
            if (target != null) {
                mob.setTarget(target);
                tryShoot(mob, target, now);
            }
        }
        soldiers.keySet().removeIf(id -> {
            Entity e = Bukkit.getEntity(id);
            return e == null || e.isDead();
        });
    }

    private LivingEntity findTarget(Mob mob, String team) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : mob.getNearbyEntities(SIGHT_RANGE, SIGHT_RANGE, SIGHT_RANGE)) {
            if (!(e instanceof LivingEntity living) || living.isDead()) {
                continue;
            }
            if (e.getUniqueId().equals(mob.getUniqueId())) {
                continue;
            }
            String other = teamOf(e);
            boolean valid;
            if (TEAM_DUSMAN.equals(team)) {
                // Enemy soldiers attack cheri soldiers and all players.
                valid = TEAM_CHERI.equals(other) || e instanceof Player;
            } else {
                // Cheri soldiers only fight enemy soldiers.
                valid = TEAM_DUSMAN.equals(other);
            }
            if (!valid) {
                continue;
            }
            double dist = mob.getLocation().distanceSquared(e.getLocation());
            if (dist < bestDist && mob.hasLineOfSight(living)) {
                best = living;
                bestDist = dist;
            }
        }
        return best;
    }

    private void tryShoot(Mob mob, LivingEntity target, long now) {
        double dist = mob.getLocation().distance(target.getLocation());
        if (dist < SHOOT_MIN_RANGE || dist > SHOOT_MAX_RANGE) {
            return;
        }
        Long last = fireCooldown.get(mob.getUniqueId());
        if (last != null && now - last < SHOOT_COOLDOWN_TICKS * 50L) {
            return;
        }
        fireCooldown.put(mob.getUniqueId(), now);
        mob.getWorld().playSound(mob.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1.0f, 0.8f);
        mob.getWorld().spawnParticle(Particle.SMOKE, mob.getEyeLocation(), 5, 0.1, 0.1, 0.1, 0.01);
        target.damage(SOLDIER_SHOT_DAMAGE, mob);
    }

    public void handleDeath(UUID id) {
        soldiers.remove(id);
        fireCooldown.remove(id);
    }
}
