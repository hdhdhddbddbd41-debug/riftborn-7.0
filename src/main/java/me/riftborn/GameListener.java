package me.riftborn;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.block.Crafter;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.Particle;
import org.bukkit.util.Vector;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class GameListener implements Listener {
    private final RiftbornPlugin plugin;
    private final Map<String, Long> weaponCooldowns = new HashMap<>();
    private final Map<String, Long> weaponUltimateCooldowns = new HashMap<>();
    private final Map<UUID, Long> lastUltimateTrigger = new HashMap<>();

    public GameListener(RiftbornPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void join(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        plugin.data().init(p);
        plugin.items().discover(p);
        plugin.items().ensureRiftFocus(p);
        Rift r = plugin.data().rift(p);
        p.sendMessage(Component.text("Your Rift: " + r.title + ". Type /rift for help.", r.color));
    }

    @EventHandler
    public void quit(PlayerQuitEvent e) {
        plugin.clearHud(e.getPlayer());
    }

    /** Off Hand activates ability 1; Sneak + Off Hand activates ability 2.
     * A critical melee hit while sneaking activates the ultimate by default. */
    @EventHandler(ignoreCancelled = true)
    public void swap(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        // Only the main-hand Rift focus intercepts the swap key. Ordinary offhands remain vanilla.
        ItemStack held = p.getInventory().getItemInMainHand();
        if (plugin.items().isRiftFocus(held, p)) {
            e.setCancelled(true); // activate; never move the Rift focus into the offhand
            if (plugin.binds().trigger(p, "OFFHAND")) return;
            if (!plugin.data().keysEnabled(p)) return;
            plugin.abilities().use(p, p.isSneaking() ? 2 : 1);
            return;
        }
        String weaponId = plugin.items().idOf(held);
        if (weaponId != null && weaponId.startsWith("weapon_")) {
            e.setCancelled(true); // weapon bind also never swaps the held weapon
            useWeapon(p, weaponId.substring("weapon_".length()), p.isSneaking());
        }
    }

    @EventHandler
    public void use(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = e.getItem();
        String id = plugin.items().idOf(item);
        Player p = e.getPlayer();
        if (id == null) {
            if (plugin.items().isHoldingRiftFocus(p) && plugin.binds().trigger(p, "RIGHT")) e.setCancelled(true);
            return;
        }
        if (id.startsWith("weapon_")) return; // weapon skills use offhand/crouch-offhand/critical-hit binds
        e.setCancelled(true);
        PlayerData data = plugin.data();
        if (id.equals("rift_focus")) {
            // Rift abilities use the dedicated offhand/crouch-offhand/critical-hit triggers.
            if (!plugin.items().isRiftFocus(item, p)) p.sendMessage(Component.text("This Rift focus is bound to another player.", NamedTextColor.RED));
        } else if (id.equals("shard")) {
            if (data.shards(p) >= plugin.getConfig().getInt("max-shards")) {
                p.sendMessage(Component.text("You're already at max shards.", NamedTextColor.RED));
                return;
            }
            item.subtract();
            data.setShards(p, data.shards(p) + 1);
            p.sendMessage(Component.text("Shards: " + data.shards(p), NamedTextColor.LIGHT_PURPLE));
        } else if (id.equals("upgrader")) {
            if (data.tier(p) >= 2) {
                p.sendMessage(Component.text("You're already Tier II.", NamedTextColor.RED));
                return;
            }
            item.subtract();
            data.setTier(p, 2);
            plugin.items().refreshRiftFocus(p);
            p.sendMessage(Component.text("Your Rift is now Tier II!", NamedTextColor.GOLD));
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        } else if (id.equals("core")) {
            item.subtract();
            Rift next = data.randomRift(data.rift(p));
            data.setRift(p, next);
            plugin.items().refreshRiftFocus(p);
            p.sendMessage(Component.text("You are now " + next.title + "!", next.color));
        }
    }

    private void useWeapon(Player p, String weapon, boolean alternate) {
        long now = System.currentTimeMillis();
        String cooldownKey = p.getUniqueId() + ":" + weapon;
        long until = weaponCooldowns.getOrDefault(cooldownKey, 0L);
        if (until > now) {
            p.sendActionBar(Component.text("Weapon recharging: " + ((until - now + 999) / 1000) + "s", NamedTextColor.RED));
            return;
        }
        weaponCooldowns.put(cooldownKey, now + plugin.getConfig().getLong("weapon.skill-cooldown-seconds", 12) * 1000L);
        Vector look = p.getLocation().getDirection();
        switch (weapon) {
            case "void_reaver" -> {
                if (alternate) {
                    for (LivingEntity target : nearby(p, 8, 4, 8)) {
                        weaponDamage(target, 19, p, false); target.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 0));
                        target.setVelocity(new Vector(0, 1.15, 0));
                    }
                    p.getWorld().spawnParticle(Particle.REVERSE_PORTAL, p.getLocation(), 260, 3, 1.5, 3, 0.15);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 1.5f, 0.8f);
                } else {
                    p.setVelocity(look.multiply(2.55).setY(0.5));
                    for (LivingEntity target : nearby(p, 4.5, 3.5, 4.5)) {
                        weaponDamage(target, 11, p, false); target.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 70, 0));
                        target.setVelocity(target.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(0.8).setY(0.35));
                    }
                    p.getWorld().spawnParticle(Particle.REVERSE_PORTAL, p.getLocation(), 160, 1.3, 1, 1.3, 0.12);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.5f, 0.6f);
                }
            }
            case "bloodfang" -> {
                int hits = 0;
                if (alternate) {
                    for (LivingEntity target : nearby(p, 9, 4, 9)) {
                        weaponDamage(target, 17, p, false); target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 1));
                        p.heal(4); hits++;
                    }
                    p.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, p.getLocation(), 240, 3, 1.5, 3, 0.1);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1.8f, 0.6f);
                } else {
                    p.setVelocity(look.multiply(1.9).setY(0.4));
                    for (LivingEntity target : nearby(p, 5, 3.5, 5)) {
                        weaponDamage(target, 10, p, false); target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 80, 0));
                        p.heal(2.5); hits++;
                    }
                    if (hits > 0) p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 80, 1));
                    p.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, p.getLocation(), 120, 1.2, 1, 1.2, 0.1);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1.2f, 0.8f);
                }
            }
            case "stormbreaker" -> {
                p.getWorld().strikeLightningEffect(p.getLocation());
                for (LivingEntity target : nearby(p, alternate ? 12 : 7, 5, alternate ? 12 : 7)) {
                    weaponDamage(target, alternate ? 23 : 14, p, false);
                    target.setVelocity(alternate ? new Vector(0, 2.0, 0) : new Vector(0, 1.55, 0));
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 70, alternate ? 3 : 1));
                    p.getWorld().strikeLightningEffect(target.getLocation());
                }
                p.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, p.getLocation(), alternate ? 360 : 180, 4, 2, 4, 0.2);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.8f, alternate ? 0.55f : 0.8f);
            }
            case "rift_spear" -> {
                if (!alternate) {
                    p.setVelocity(look.clone().multiply(1.55).setY(0.35));
                    for (LivingEntity target : nearby(p, 3.5, 2.5, 3.5)) {
                        weaponDamage(target, 13, p, false);
                        target.setVelocity(look.clone().multiply(1.1).setY(0.25));
                    }
                    p.getWorld().spawnParticle(Particle.END_ROD, p.getLocation().add(0, 1, 0), 90, 1.2, 0.8, 1.2, 0.08);
                    p.getWorld().playSound(p.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_3, 1.8f, 0.8f);
                } else {
                    for (LivingEntity target : nearby(p, 8, 4, 8)) {
                        weaponDamage(target, 16, p, false);
                        target.setGlowing(true);
                    }
                    p.getWorld().spawnParticle(Particle.FIREWORK, p.getLocation(), 220, 5, 2, 5, 0.12);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.5f, 1.5f);
                }
            }
            case "soul_harvester" -> {
                int hits = 0;
                for (LivingEntity target : nearby(p, alternate ? 11 : 8, 5, alternate ? 11 : 8)) {
                    weaponDamage(target, alternate ? 18 : 9, p, false);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, alternate ? 180 : 120, alternate ? 2 : 1));
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 90, 1));
                    p.heal(alternate ? 4 : 1.5); hits++;
                }
                if (hits >= 1) p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 1));
                if (alternate) p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 120, 2));
                p.getWorld().spawnParticle(Particle.SOUL, p.getLocation(), alternate ? 320 : 180, 4, 2, 4, 0.15);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_EVOKER_CAST_SPELL, 1.8f, alternate ? 0.45f : 0.65f);
            }
            default -> { return; }
        }
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.6f);
    }

    /** Third weapon skill: a separate critical-hit finisher for each legendary weapon. */
    private void useWeaponUltimate(Player p, String weapon) {
        String key = p.getUniqueId() + ":" + weapon;
        long now = System.currentTimeMillis();
        long until = weaponUltimateCooldowns.getOrDefault(key, 0L);
        if (until > now) {
            p.sendActionBar(Component.text("Weapon finisher recharging: " + ((until - now + 999) / 1000) + "s", NamedTextColor.RED));
            return;
        }
        weaponUltimateCooldowns.put(key, now + plugin.getConfig().getLong("weapon.finisher-cooldown-seconds", 30) * 1000L);
        switch (weapon) {
            case "void_reaver" -> {
                for (LivingEntity t : nearby(p, 12, 6, 12)) { weaponDamage(t, 28, p, true); t.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 180, 1)); t.setVelocity(new Vector(0, 1.6, 0)); }
                p.getWorld().spawnParticle(Particle.REVERSE_PORTAL, p.getLocation(), 500, 6, 2, 6, 0.2);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 2f, 0.55f);
            }
            case "bloodfang" -> {
                int hits = 0;
                for (LivingEntity t : nearby(p, 12, 6, 12)) { weaponDamage(t, 25, p, true); t.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 200, 2)); hits++; }
                p.heal(Math.min(20, hits * 4.0));
                p.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, p.getLocation(), 420, 5, 2, 5, 0.15);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 2f, 0.5f);
            }
            case "stormbreaker" -> {
                for (LivingEntity t : nearby(p, 14, 7, 14)) { weaponDamage(t, 26, p, true); t.getWorld().strikeLightningEffect(t.getLocation()); t.setVelocity(new Vector(0, 2.1, 0)); }
                p.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, p.getLocation(), 500, 6, 3, 6, 0.2);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 2f, 0.55f);
            }
            case "soul_harvester" -> {
                int hits = 0;
                for (LivingEntity t : nearby(p, 12, 6, 12)) { weaponDamage(t, 24, p, true); t.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 220, 2)); t.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 160, 2)); hits++; }
                p.heal(Math.min(16, hits * 3.0));
                p.getWorld().spawnParticle(Particle.SOUL, p.getLocation(), 450, 5, 2, 5, 0.15);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 1.5f, 0.7f);
            }
            case "rift_spear" -> {
                for (LivingEntity t : nearby(p, 15, 7, 15)) { weaponDamage(t, 30, p, true); t.setGlowing(true); t.setVelocity(new Vector(0, 2.4, 0)); }
                p.getWorld().spawnParticle(Particle.END_ROD, p.getLocation(), 500, 6, 3, 6, 0.18);
                p.getWorld().spawnParticle(Particle.FIREWORK, p.getLocation(), 180, 5, 2, 5, 0.12);
                p.getWorld().playSound(p.getLocation(), Sound.ITEM_TRIDENT_THUNDER, 2f, 0.7f);
            }
            default -> { return; }
        }
        p.sendActionBar(Component.text(weapon.replace('_', ' ').toUpperCase() + " • FINISHER", NamedTextColor.LIGHT_PURPLE));
    }

    /** Keeps weapon abilities threatening without allowing one button to delete geared players. */
    private void weaponDamage(LivingEntity target, double damage, Player attacker, boolean finisher) {
        double applied = damage;
        if (target instanceof Player) {
            String path = finisher ? "weapon.player-finisher-cap" : "weapon.player-hit-cap";
            double fallback = finisher ? 9.0 : 7.0;
            applied = Math.min(damage, plugin.getConfig().getDouble(path, fallback));
        }
        target.damage(applied, attacker);
    }

    private java.util.List<LivingEntity> nearby(Player p, double x, double y, double z) {
        return p.getNearbyEntities(x, y, z).stream()
                .filter(entity -> entity instanceof LivingEntity && entity != p)
                .map(entity -> (LivingEntity) entity)
                .limit(Math.max(1, plugin.getConfig().getInt("weapon.max-aoe-targets", 4)))
                .toList();
    }

    /** Any real airborne critical hit can trigger the Rift ultimate; crouching is not required. */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void crouchCriticalUltimate(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player p) || !(e.getEntity() instanceof LivingEntity) || e.getEntity() == p) return;
        ItemStack held = p.getInventory().getItemInMainHand();
        String heldId = plugin.items().idOf(held);
        if (heldId != null && heldId.startsWith("weapon_")) {
            // Weapon finisher bind: crouch while landing a melee hit with the weapon in main hand.
            if (p.isSneaking()) useWeaponUltimate(p, heldId.substring("weapon_".length()));
            return;
        }
        // Rift ability III uses a real airborne critical hit.
        boolean critical = p.getFallDistance() > 0.0F && !p.isOnGround()
                && !p.isSprinting() && !p.isInsideVehicle() && !p.isInWater()
                && !p.hasPotionEffect(PotionEffectType.BLINDNESS);
        if (!critical) return;
        if (!plugin.items().isRiftFocus(held, p)
                || plugin.data().shards(p) < plugin.getConfig().getInt("ultimate-shards")
                || plugin.data().cooldownLeft(p, 3) > 0) return;
        long now = System.currentTimeMillis();
        long last = lastUltimateTrigger.getOrDefault(p.getUniqueId(), 0L);
        if (now - last < 1200L) return;
        lastUltimateTrigger.put(p.getUniqueId(), now);
        e.setDamage(e.getDamage() * plugin.getConfig().getDouble("ultimate-critical-multiplier", 2.0));
        plugin.abilities().use(p, 3);
    }

    @EventHandler
    public void death(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        e.getDrops().removeIf(plugin.items()::isRiftFocus);
        PlayerData data = plugin.data();
        data.setInstability(victim, 0);
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim) || data.shards(victim) == 0) return;
        if (!data.claimKill(killer, victim.getUniqueId())) return;
        data.setShards(victim, data.shards(victim) - 1);
        if (data.shards(killer) >= plugin.getConfig().getInt("max-shards")) {
            e.getDrops().add(plugin.items().shard());
        } else {
            data.setShards(killer, data.shards(killer) + 1);
        }
        killer.sendMessage(Component.text("You stole a shard from " + victim.getName(), NamedTextColor.LIGHT_PURPLE));
        victim.sendMessage(Component.text("You lost a shard. Now: " + data.shards(victim), NamedTextColor.RED));
    }

    @EventHandler(ignoreCancelled = true)
    public void fall(EntityDamageEvent e) {
        if (e.getCause() == EntityDamageEvent.DamageCause.FALL && e.getEntity() instanceof Player p
                && plugin.data().rift(p) == Rift.GALE && plugin.data().shards(p) > 0) {
            e.setCancelled(true);
        }
    }

    /** Frost slows attackers, Blood heals on melee hits. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void combat(EntityDamageByEntityEvent e) {
        if (e.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        PlayerData data = plugin.data();
        if (e.getEntity() instanceof Player v && data.shards(v) > 0 && data.rift(v) == Rift.FROST
                && e.getDamager() instanceof LivingEntity attacker) {
            attacker.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, data.tier(v) - 1));
        }
        if (e.getDamager() instanceof Player a && !a.isDead() && data.shards(a) > 0 && data.rift(a) == Rift.BLOOD) {
            a.heal(data.tier(a));
        }
    }



    @EventHandler(ignoreCancelled = true)
    public void protectRiftFocusDrop(PlayerDropItemEvent e) {
        if (plugin.items().isRiftFocus(e.getItemDrop().getItemStack())) {
            e.setCancelled(true);
            e.getPlayer().sendActionBar(Component.text("Your Rift focus is bound to you.", NamedTextColor.LIGHT_PURPLE));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void protectRiftFocusMove(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        boolean boundHotbarSwap = e.getHotbarButton() >= 0
                && plugin.items().isRiftFocus(p.getInventory().getItem(e.getHotbarButton()), p);
        if (plugin.items().isRiftFocus(e.getCurrentItem()) || plugin.items().isRiftFocus(e.getCursor()) || boundHotbarSwap) {
            e.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void protectRiftFocusDrag(InventoryDragEvent e) {
        if (plugin.items().isRiftFocus(e.getOldCursor())) e.setCancelled(true);
    }

    @EventHandler
    public void respawn(PlayerRespawnEvent e) {
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> plugin.items().ensureRiftFocus(e.getPlayer()));
    }

    /** Crafting a Riftborn weapon consumes the recipe and starts its ten-minute ritual. */
    @EventHandler(ignoreCancelled = true)
    public void weaponCraft(CraftItemEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String id = plugin.items().idOf(e.getCurrentItem());
        if (id == null || !id.startsWith("weapon_")) return;
        e.setCancelled(true);
        ItemStack[] matrix = e.getInventory().getMatrix();
        for (int slot = 0; slot < matrix.length; slot++) {
            ItemStack ingredient = matrix[slot];
            if (ingredient != null && !ingredient.getType().isAir()) {
                ingredient.setAmount(ingredient.getAmount() - 1);
                if (ingredient.getAmount() <= 0) matrix[slot] = null;
            }
        }
        e.getInventory().setMatrix(matrix);
        String weaponId = id.substring("weapon_".length());
        String name = switch (weaponId) {
            case "void_reaver" -> "Void Reaver";
            case "bloodfang" -> "Bloodfang";
            case "stormbreaker" -> "Stormbreaker";
            case "soul_harvester" -> "Soul Harvester";
            case "rift_spear" -> "Astral Rift Spear";
            default -> "Unknown Weapon";
        };
        plugin.weaponRituals().start(p.getLocation(), weaponId, name);
        p.sendMessage(Component.text("Your ingredients have awakened a Rift ritual. The weapon will drop here in 10 minutes.", NamedTextColor.LIGHT_PURPLE));
        p.closeInventory();
    }

    /** Stops custom items being used up by the Crafter block. */
    @EventHandler(ignoreCancelled = true)
    public void crafter(CrafterCraftEvent e) {
        if (!(e.getBlock().getState() instanceof Crafter c)) return;
        for (ItemStack i : c.getInventory().getContents()) {
            if (plugin.items().idOf(i) != null) {
                e.setCancelled(true);
                return;
            }
        }
    }

    /** Stops custom items being used up in vanilla recipes. */
    @EventHandler
    public void craft(PrepareItemCraftEvent e) {
        for (ItemStack i : e.getInventory().getMatrix()) {
            if (plugin.items().idOf(i) != null) {
                e.getInventory().setResult(null);
                return;
            }
        }
    }
}
