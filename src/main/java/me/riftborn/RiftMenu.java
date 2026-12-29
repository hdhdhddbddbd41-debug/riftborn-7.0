package me.riftborn;

import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class RiftMenu implements Listener {
    private final RiftbornPlugin plugin;
    public RiftMenu(RiftbornPlugin plugin) { this.plugin = plugin; }

    private static final class Holder implements InventoryHolder {
        final String id;
        final java.util.UUID target;
        Inventory inv;
        Holder(String id) { this(id, null); }
        Holder(String id, java.util.UUID target) { this.id = id; this.target = target; }
        @Override public Inventory getInventory() { return inv; }
    }

    private ItemStack icon(Material mat, String name, NamedTextColor color, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.Arrays.stream(lore).map(s -> Component.text(s, NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false)).toList());
        meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack modelIcon(Material mat, String model, String name, NamedTextColor color, String... lore) {
        ItemStack item = icon(mat, name, color, lore);
        ItemMeta meta = item.getItemMeta();
        meta.setItemModel(new org.bukkit.NamespacedKey(plugin, model));
        item.setItemMeta(meta);
        return item;
    }

    private Inventory menu(String id, String title, int size) { return menu(id, title, size, null); }

    private Inventory menu(String id, String title, int size, java.util.UUID target) {
        Holder h = new Holder(id, target);
        h.inv = Bukkit.createInventory(h, size, Component.text(title, NamedTextColor.DARK_PURPLE));
        return h.inv;
    }

    private void frame(Inventory inv) {
        ItemStack pane = icon(Material.PURPLE_STAINED_GLASS_PANE, " ", NamedTextColor.DARK_PURPLE);
        for (int i = 0; i < inv.getSize(); i++) {
            int row = i / 9, col = i % 9;
            if (row == 0 || row == inv.getSize() / 9 - 1 || col == 0 || col == 8) inv.setItem(i, pane);
        }
    }

    public void openPlayer(Player p) {
        Inventory inv = menu("player", "✦ RIFTBORN  /  YOUR KIT", 45);
        frame(inv);
        Rift r = plugin.data().rift(p);
        inv.setItem(4, modelIcon(Material.AMETHYST_SHARD, "rift_" + r.name().toLowerCase(java.util.Locale.ROOT),
                "✦ " + r.title.toUpperCase() + " RIFT ✦", r.color,
                "Your bound Rift", "Passive: " + r.passive));
        boolean tierTwo = plugin.data().tier(p) >= 2;
        inv.setItem(10, modelIcon(Material.ENDER_EYE, "ability_one", (tierTwo ? "ASCENDANT I: " : "I: ") + r.first.toUpperCase(), r.color,
                "Trigger: Rift focus + offhand bind", "Cooldown: " + r.firstCooldown + "s", "Tier " + plugin.data().tier(p) + " ability"));
        inv.setItem(12, modelIcon(Material.END_CRYSTAL, "ability_two", (tierTwo ? "ASCENDANT II: " : "II: ") + r.second.toUpperCase(), r.color,
                "Trigger: Crouch + offhand bind with Rift focus", "Cooldown: " + r.secondCooldown + "s", "Tier " + plugin.data().tier(p) + " ability"));
        inv.setItem(14, modelIcon(Material.NETHER_STAR, "ability_three", (tierTwo ? "ASCENDANT III: " : "III: ") + r.ultimate.toUpperCase(), r.color,
                "Trigger: Land a critical hit with Rift focus in main hand", "Cooldown: " + r.ultimateCooldown + "s", "Tier " + plugin.data().tier(p) + " ability"));
        inv.setItem(16, icon(Material.NETHER_STAR, "MYTHIC RIFT", NamedTextColor.DARK_PURPLE,
                "Unlocked: " + plugin.data().mythic(p).replace('_', ' '), "Two independent abilities: /rift mythic 1 and /rift mythic 2.", "Both unlock immediately when granted."));
        inv.setItem(18, icon(Material.NETHERITE_SWORD, "WEAPON ARCHIVE", NamedTextColor.GOLD,
                "Discover the five forged Riftborn weapons, including the Astral Rift Spear."));
        inv.setItem(20, icon(Material.KNOWLEDGE_BOOK, "FORGING RECIPES", NamedTextColor.AQUA,
                "View all Riftborn crafting recipes."));
        inv.setItem(22, icon(Material.ECHO_SHARD, "RIFT SHARDS", NamedTextColor.LIGHT_PURPLE,
                "Stored: " + plugin.data().shards(p), "Click to withdraw one shard."));
        inv.setItem(24, icon(Material.TRIPWIRE_HOOK, "COMMAND BINDS", NamedTextColor.YELLOW,
                "Configure supported action binds.", "Use /riftbind help."));
        inv.setItem(31, icon(Material.REDSTONE_TORCH, "ABILITY INPUTS: " +
                (plugin.data().keysEnabled(p) ? "ENABLED" : "DISABLED"), NamedTextColor.YELLOW,
                "Toggle Rift ability inputs."));
        inv.setItem(40, icon(Material.BARRIER, "CLOSE", NamedTextColor.RED, "Close this menu."));
        p.openInventory(inv);
    }

    public void openAdmin(Player p) {
        if (!p.hasPermission("riftborn.admin")) {
            p.sendMessage(Component.text("OP only.", NamedTextColor.RED)); return;
        }
        Inventory inv = menu("admin", "✦ RIFTBORN  /  FORGE CONTROL", 54);
        frame(inv);
        inv.setItem(4, icon(Material.NETHER_STAR, "ADMIN FORGE", NamedTextColor.LIGHT_PURPLE,
                "Grant weapons, crafted items and Mythic powers.", "Only operators can access this menu."));
        inv.setItem(10, adminWeapon("void_reaver", Material.NETHERITE_SWORD, "VOID REAVER",
                "Rift dash • void burst • aggressive engage"));
        inv.setItem(12, adminWeapon("bloodfang", Material.NETHERITE_SWORD, "BLOODFANG",
                "Blood lunge • lifesteal • chase pressure"));
        inv.setItem(14, adminWeapon("stormbreaker", Material.NETHERITE_AXE, "STORMBREAKER",
                "Lightning slam • launch • area control"));
        inv.setItem(16, adminWeapon("soul_harvester", Material.NETHERITE_HOE, "SOUL HARVESTER",
                "Soul reap • wither • sustain"));
        inv.setItem(18, adminWeapon("rift_spear", Material.TRIDENT, "ASTRAL RIFT SPEAR",
                "Legendary spear • Starpiercer • Riftstorm"));
        inv.setItem(28, icon(Material.NETHER_STAR, "RIFT UPGRADER", NamedTextColor.GOLD,
                "Give one custom Upgrader.", "Right-click to upgrade a normal Rift to Tier II."));
        inv.setItem(30, icon(Material.HEART_OF_THE_SEA, "RIFT REROLLER", NamedTextColor.AQUA,
                "Give one custom Reroller.", "Right-click to reroll a normal Rift.", "Never rolls a Mythic."));
        inv.setItem(32, icon(Material.END_CRYSTAL, "MYTHIC I  •  RIFT GOD", NamedTextColor.DARK_PURPLE,
                "Admin-only Mythic unlock.", "Click to grant RIFT GOD to yourself."));
        inv.setItem(34, icon(Material.DRAGON_EGG, "MYTHIC II  •  VOID APOCALYPSE", NamedTextColor.DARK_PURPLE,
                "Admin-only Mythic unlock.", "Click to grant VOID APOCALYPSE to yourself."));
        inv.setItem(38, icon(Material.END_PORTAL_FRAME, "OPEN RIFT TEAR", NamedTextColor.LIGHT_PURPLE,
                "Start the shared capture event here."));
        inv.setItem(40, icon(Material.BARRIER, "CLOSE RIFT TEAR", NamedTextColor.RED,
                "Stop the currently active tear."));
        inv.setItem(42, icon(Material.REPEATER, "RELOAD CONFIG", NamedTextColor.YELLOW,
                "Reload Riftborn configuration."));
        inv.setItem(22, icon(Material.PLAYER_HEAD, "SELECT PLAYER", NamedTextColor.AQUA,
                "Choose who receives rifts, weapons and upgrades."));
        inv.setItem(49, icon(Material.BOOK, "PLAYER RECIPES", NamedTextColor.AQUA,
                "Open the full recipe guide."));
        p.openInventory(inv);
    }

    private ItemStack adminWeapon(String id, Material material, String title, String detail) {
        return icon(material, title, NamedTextColor.GOLD, detail, "Click to give yourself this weapon.",
                "Crafting it normally starts a 10-minute ritual.");
    }

    private void openAdminPlayers(Player admin) {
        Inventory inv = menu("admin_players", "RIFTBORN / SELECT PLAYER", 54);
        frame(inv);
        int slot = 10;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (slot > 43) break;
            if (slot % 9 == 8) slot += 2;
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            org.bukkit.inventory.meta.SkullMeta meta = (org.bukkit.inventory.meta.SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(target);
            meta.displayName(Component.text(target.getName(), NamedTextColor.AQUA));
            meta.lore(List.of(Component.text("Click to manage this player", NamedTextColor.GRAY),
                    Component.text("Current Rift: " + plugin.data().rift(target).title, NamedTextColor.LIGHT_PURPLE)));
            meta.getPersistentDataContainer().set(new org.bukkit.NamespacedKey(plugin, "admin_target"),
                    org.bukkit.persistence.PersistentDataType.STRING, target.getUniqueId().toString());
            head.setItemMeta(meta);
            inv.setItem(slot++, head);
        }
        inv.setItem(49, icon(Material.ARROW, "BACK", NamedTextColor.WHITE, "Return to admin forge."));
        admin.openInventory(inv);
    }

    private void openAdminTarget(Player admin, java.util.UUID targetId) {
        Player target = Bukkit.getPlayer(targetId);
        if (target == null) { admin.sendMessage(Component.text("That player is no longer online.", NamedTextColor.RED)); openAdminPlayers(admin); return; }
        Inventory inv = menu("admin_target", "MANAGE / " + target.getName(), 54, targetId);
        frame(inv);
        inv.setItem(4, icon(Material.PLAYER_HEAD, target.getName(), NamedTextColor.AQUA,
                "Current Rift: " + plugin.data().rift(target).title,
                "Tier: " + plugin.data().tier(target), "Mythic: " + plugin.data().mythic(target)));
        inv.setItem(9, icon(Material.AMETHYST_SHARD, "RIFTS", NamedTextColor.LIGHT_PURPLE, "Select a Rift to assign."));
        inv.setItem(27, icon(Material.NETHERITE_SWORD, "WEAPONS", NamedTextColor.GOLD, "Give a custom weapon."));
        inv.setItem(36, icon(Material.ENCHANTED_BOOK, "ABILITIES & TIERS", NamedTextColor.AQUA, "Manage Tier I / Tier II and Mythic abilities."));
        Rift[] rifts = Rift.values();
        for (int i = 0; i < rifts.length; i++) {
            Rift r = rifts[i];
            inv.setItem(10 + i, icon(Material.AMETHYST_SHARD, r.title + " Rift", r.color,
                    "Assign this Rift to " + target.getName(), "Replaces their current Rift immediately."));
        }
        inv.setItem(28, plugin.items().weapon("void_reaver"));
        inv.setItem(29, plugin.items().weapon("bloodfang"));
        inv.setItem(30, plugin.items().weapon("stormbreaker"));
        inv.setItem(31, plugin.items().weapon("soul_harvester"));
        inv.setItem(32, plugin.items().weapon("rift_spear"));
        inv.setItem(37, icon(Material.NETHER_STAR, "SET TIER II", NamedTextColor.GOLD, "Unlock the three Ascendant abilities."));
        inv.setItem(38, icon(Material.IRON_INGOT, "RESET TO TIER I", NamedTextColor.WHITE, "Restore the base ability set."));
        inv.setItem(39, icon(Material.END_CRYSTAL, "GRANT RIFT GOD", NamedTextColor.DARK_PURPLE, "Assign Mythic Rift I."));
        inv.setItem(40, icon(Material.DRAGON_EGG, "GRANT VOID APOCALYPSE", NamedTextColor.DARK_PURPLE, "Assign Mythic Rift II."));
        inv.setItem(42, icon(Material.CLOCK, "RESET COOLDOWNS", NamedTextColor.YELLOW, "Clear all ability cooldowns."));
        inv.setItem(49, icon(Material.ARROW, "BACK", NamedTextColor.WHITE, "Return to player selector."));
        admin.openInventory(inv);
    }

    public void openRecipes(Player p) {
        Inventory inv = menu("recipes", "✦ RIFTBORN  /  FORGING CODEX", 54);
        frame(inv);
        inv.setItem(4, icon(Material.KNOWLEDGE_BOOK, "THE RIFT FORGE", NamedTextColor.LIGHT_PURPLE,
                "Seven custom recipes. Five weapons require a 10-minute ritual.",
                "Crafting a weapon starts the ritual at your crafting location."));
        // Utility item recipes
        inv.setItem(10, icon(Material.HEART_OF_THE_SEA, "RIFT REROLLER", NamedTextColor.AQUA,
                "4 Echo Shards • 4 Netherite Ingots • 1 End Crystal",
                "Right-click to reroll a normal Rift. Mythics are excluded."));
        inv.setItem(12, ingredient(Material.ECHO_SHARD, "Echo Shard ×4"));
        inv.setItem(13, ingredient(Material.NETHERITE_INGOT, "Netherite Ingot ×4"));
        inv.setItem(14, ingredient(Material.END_CRYSTAL, "End Crystal ×1"));
        inv.setItem(19, icon(Material.NETHER_STAR, "RIFT UPGRADER", NamedTextColor.GOLD,
                "4 Netherite Blocks • 4 Echo Shards • 1 Nether Star",
                "Right-click to upgrade your normal Rift to Tier II."));
        inv.setItem(21, ingredient(Material.NETHERITE_BLOCK, "Netherite Block ×4"));
        inv.setItem(22, ingredient(Material.ECHO_SHARD, "Echo Shard ×4"));
        inv.setItem(23, ingredient(Material.NETHER_STAR, "Nether Star ×1"));
        // Weapon recipes
        inv.setItem(28, icon(Material.NETHERITE_SWORD, "VOID REAVER", NamedTextColor.DARK_PURPLE,
                "4 Ancient Debris • 2 Netherite Ingots • 1 Echo Shard",
                "1 End Crystal • 1 Respawn Anchor", "Crafting starts a 10-minute ritual."));
        inv.setItem(29, icon(Material.NETHERITE_SWORD, "BLOODFANG", NamedTextColor.DARK_RED,
                "2 Beacons • 2 Netherite Ingots • 2 Ancient Debris",
                "2 Hearts of the Sea • 1 Nether Star", "Crafting starts a 10-minute ritual."));
        inv.setItem(30, icon(Material.NETHERITE_AXE, "STORMBREAKER", NamedTextColor.YELLOW,
                "2 Lightning Rods • 1 Netherite Block • 2 End Crystals",
                "1 Echo Shard • 1 Ancient Debris", "Crafting starts a 10-minute ritual."));
        inv.setItem(31, icon(Material.NETHERITE_HOE, "SOUL HARVESTER", NamedTextColor.AQUA,
                "2 Wither Skeleton Skulls • 2 Ancient Debris",
                "2 Echo Shards • 1 Netherite Ingot • 1 Nether Star",
                "Crafting starts a 10-minute ritual."));
        inv.setItem(32, icon(Material.TRIDENT, "ASTRAL RIFT SPEAR", NamedTextColor.LIGHT_PURPLE,
                "Top row: Nether Star • Echo Shard • End Crystal",
                "Middle: Netherite Ingot in centre; bottom: Netherite Ingot in centre",
                "Loyalty III • Impaling V • Unbreaking III"));
        inv.setItem(49, icon(Material.ARROW, "BACK", NamedTextColor.WHITE, "Return to your player menu."));
        p.openInventory(inv);
    }

    private ItemStack ingredient(Material material, String name) {
        return icon(material, name, NamedTextColor.WHITE, "Required crafting material.");
    }

    private void openRecipePattern(Player p, String id) {
        Inventory inv = menu("recipe_pattern:" + id, "RIFT FORGE / " + id.replace('_', ' ').toUpperCase(), 54);
        frame(inv);
        String[] shape;
        java.util.Map<Character, Material> materials = new java.util.HashMap<>();
        switch (id) {
            case "reroller" -> { shape = new String[]{"ENE", "NCN", "ENE"}; materials.put('E', Material.ECHO_SHARD); materials.put('N', Material.NETHERITE_INGOT); materials.put('C', Material.END_CRYSTAL); }
            case "upgrader" -> { shape = new String[]{"NEN", "ESE", "NEN"}; materials.put('N', Material.NETHERITE_BLOCK); materials.put('E', Material.ECHO_SHARD); materials.put('S', Material.NETHER_STAR); }
            case "void_reaver" -> { shape = new String[]{"ANA", "ECR", "ANA"}; materials.put('A', Material.ANCIENT_DEBRIS); materials.put('N', Material.NETHERITE_INGOT); materials.put('E', Material.ECHO_SHARD); materials.put('C', Material.END_CRYSTAL); materials.put('R', Material.RESPAWN_ANCHOR); }
            case "bloodfang" -> { shape = new String[]{"BNA", "HSH", "ANB"}; materials.put('B', Material.BEACON); materials.put('N', Material.NETHERITE_INGOT); materials.put('A', Material.ANCIENT_DEBRIS); materials.put('H', Material.HEART_OF_THE_SEA); materials.put('S', Material.NETHER_STAR); }
            case "stormbreaker" -> { shape = new String[]{"LNL", "CEC", "ANA"}; materials.put('L', Material.LIGHTNING_ROD); materials.put('N', Material.NETHERITE_BLOCK); materials.put('C', Material.END_CRYSTAL); materials.put('E', Material.ECHO_SHARD); materials.put('A', Material.ANCIENT_DEBRIS); }
            case "soul_harvester" -> { shape = new String[]{"WAW", "ENE", "ASA"}; materials.put('W', Material.WITHER_SKELETON_SKULL); materials.put('A', Material.ANCIENT_DEBRIS); materials.put('E', Material.ECHO_SHARD); materials.put('N', Material.NETHERITE_INGOT); materials.put('S', Material.NETHER_STAR); }
            case "rift_spear" -> { shape = new String[]{"AEC", " N ", " N "}; materials.put('A', Material.NETHER_STAR); materials.put('E', Material.ECHO_SHARD); materials.put('C', Material.END_CRYSTAL); materials.put('N', Material.NETHERITE_INGOT); }
            default -> { p.sendMessage(Component.text("Unknown recipe.", NamedTextColor.RED)); return; }
        }
        int[] slots = {10,11,12,19,20,21,28,29,30};
        for (int i = 0; i < 9; i++) {
            char symbol = shape[i / 3].charAt(i % 3);
            if (symbol == ' ') continue;
            Material material = materials.get(symbol);
            inv.setItem(slots[i], ingredient(material, symbol + " • " + material.name().replace('_', ' ')));
        }
        ItemStack output = switch (id) {
            case "reroller" -> plugin.items().core();
            case "upgrader" -> plugin.items().upgrader();
            default -> plugin.items().weapon(id);
        };
        inv.setItem(34, output);
        inv.setItem(49, icon(Material.ARROW, "BACK", NamedTextColor.WHITE, "Return to the recipe index."));
        p.openInventory(inv);
    }

    public void openWeapons(Player p) {
        Inventory inv = menu("weapons", "✦ RIFTBORN  /  WEAPON ARCHIVE", 27);
        frame(inv);
        inv.setItem(10, plugin.items().weapon("void_reaver"));
        inv.setItem(12, plugin.items().weapon("bloodfang"));
        inv.setItem(14, plugin.items().weapon("stormbreaker"));
        inv.setItem(16, plugin.items().weapon("soul_harvester"));
        inv.setItem(20, plugin.items().weapon("rift_spear"));
        inv.setItem(22, icon(Material.ARROW, "BACK", NamedTextColor.WHITE, "Return to player menu."));
        p.openInventory(inv);
    }

    @EventHandler
    public void click(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p) || !(e.getInventory().getHolder() instanceof Holder h)) return;
        e.setCancelled(true);
        if (e.getClickedInventory() != e.getInventory()) return;
        int slot = e.getRawSlot();
        if (h.id.startsWith("recipe_pattern:")) {
            if (slot == 49) openRecipes(p);
            return;
        }
        switch (h.id) {
            case "player" -> {
                switch (slot) {
                    case 14 -> { p.closeInventory(); plugin.abilities().use(p, 3); }
                    case 16 -> { p.closeInventory(); p.sendMessage(Component.text("Use /rift mythic 1 or /rift mythic 2 for your separate Mythic abilities.", NamedTextColor.LIGHT_PURPLE)); }
                    case 18 -> openWeapons(p);
                    case 20 -> openRecipes(p);
                    case 22 -> {
                        if (plugin.data().shards(p) > 0 && p.getInventory().firstEmpty() != -1) {
                            plugin.data().setShards(p, plugin.data().shards(p) - 1);
                            p.getInventory().addItem(plugin.items().shard());
                        } else p.sendMessage(Component.text("No shards available or inventory full.", NamedTextColor.RED));
                        p.closeInventory();
                    }
                    case 31 -> { plugin.data().toggleKeys(p); openPlayer(p); }
                    case 40 -> p.closeInventory();
                    default -> { }
                }
            }
            case "admin" -> {
                if (!p.hasPermission("riftborn.admin")) return;
                switch (slot) {
                    case 10 -> give(p, plugin.items().weapon("void_reaver"), "Void Reaver");
                    case 12 -> give(p, plugin.items().weapon("bloodfang"), "Bloodfang");
                    case 14 -> give(p, plugin.items().weapon("stormbreaker"), "Stormbreaker");
                    case 16 -> give(p, plugin.items().weapon("soul_harvester"), "Soul Harvester");
                    case 18 -> give(p, plugin.items().weapon("rift_spear"), "Astral Rift Spear");
                    case 28 -> give(p, plugin.items().upgrader(), "Rift Upgrader");
                    case 30 -> give(p, plugin.items().core(), "Rift Reroller");
                    case 32 -> { plugin.data().setMythic(p, "RIFT_GOD"); plugin.items().refreshRiftFocus(p); p.sendMessage(Component.text("RIFT GOD Rift assigned.", NamedTextColor.DARK_PURPLE)); }
                    case 34 -> { plugin.data().setMythic(p, "VOID_APOCALYPSE"); plugin.items().refreshRiftFocus(p); p.sendMessage(Component.text("VOID APOCALYPSE Rift assigned.", NamedTextColor.DARK_PURPLE)); }
                    case 38 -> p.sendMessage(Component.text(plugin.tear().start(p.getLocation()) ? "Rift Tear opened." : "A tear is already open.", NamedTextColor.LIGHT_PURPLE));
                    case 40 -> { plugin.tear().stop(); p.sendMessage(Component.text("Rift Tear closed.", NamedTextColor.RED)); }
                    case 42 -> { plugin.reloadConfig(); p.sendMessage(Component.text("Riftborn config reloaded.", NamedTextColor.GREEN)); }
                    case 22 -> openAdminPlayers(p);
                    case 49 -> openRecipes(p);
                    default -> { }
                }
            }
            case "admin_players" -> {
                if (!p.hasPermission("riftborn.admin")) return;
                if (slot == 49) { openAdmin(p); return; }
                ItemStack selected = e.getCurrentItem();
                if (selected != null && selected.hasItemMeta()) {
                    String id = selected.getItemMeta().getPersistentDataContainer().get(
                            new org.bukkit.NamespacedKey(plugin, "admin_target"), org.bukkit.persistence.PersistentDataType.STRING);
                    if (id != null) openAdminTarget(p, java.util.UUID.fromString(id));
                }
            }
            case "admin_target" -> {
                if (!p.hasPermission("riftborn.admin") || h.target == null) return;
                Player target = Bukkit.getPlayer(h.target);
                if (target == null) { p.sendMessage(Component.text("Target player went offline.", NamedTextColor.RED)); openAdminPlayers(p); return; }
                if (slot >= 10 && slot < 10 + Rift.values().length) {
                    Rift selected = Rift.values()[slot - 10];
                    plugin.data().setRift(target, selected);
                    plugin.data().resetCooldowns(target);
                    plugin.items().refreshRiftFocus(target);
                    target.sendMessage(Component.text("An admin assigned you the " + selected.title + " Rift.", selected.color));
                    p.sendMessage(Component.text("Assigned " + selected.title + " to " + target.getName() + ".", NamedTextColor.GREEN));
                    openAdminTarget(p, target.getUniqueId());
                } else if (slot >= 28 && slot <= 32) {
                    String[] ids = {"void_reaver", "bloodfang", "stormbreaker", "soul_harvester", "rift_spear"};
                    giveTo(target, plugin.items().weapon(ids[slot - 28]), ids[slot - 28].replace('_', ' '));
                    p.sendMessage(Component.text("Weapon granted to " + target.getName() + ".", NamedTextColor.GREEN));
                } else if (slot == 37) {
                    plugin.data().setTier(target, 2); plugin.items().refreshRiftFocus(target); target.sendMessage(Component.text("An admin upgraded your Rift to Tier II.", NamedTextColor.GOLD)); openAdminTarget(p, target.getUniqueId());
                } else if (slot == 38) {
                    plugin.data().setTier(target, 1); plugin.items().refreshRiftFocus(target); target.sendMessage(Component.text("An admin reset your Rift to Tier I.", NamedTextColor.WHITE)); openAdminTarget(p, target.getUniqueId());
                } else if (slot == 42) {
                    plugin.data().resetCooldowns(target); target.sendMessage(Component.text("Your Rift cooldowns were reset by an admin.", NamedTextColor.GREEN)); openAdminTarget(p, target.getUniqueId());
                } else if (slot == 39 || slot == 40) {
                    String mythic = slot == 39 ? "RIFT_GOD" : "VOID_APOCALYPSE";
                    plugin.data().setMythic(target, mythic);
                    plugin.items().refreshRiftFocus(target);
                    target.sendMessage(Component.text("Mythic Rift assigned: " + mythic.replace('_', ' '), NamedTextColor.DARK_PURPLE));
                    openAdminTarget(p, target.getUniqueId());
                } else if (slot == 49) openAdminPlayers(p);
            }
            case "recipes" -> {
                switch (slot) {
                    case 10 -> openRecipePattern(p, "reroller");
                    case 19 -> openRecipePattern(p, "upgrader");
                    case 28 -> openRecipePattern(p, "void_reaver");
                    case 29 -> openRecipePattern(p, "bloodfang");
                    case 30 -> openRecipePattern(p, "stormbreaker");
                    case 31 -> openRecipePattern(p, "soul_harvester");
                    case 32 -> openRecipePattern(p, "rift_spear");
                    case 49 -> openPlayer(p);
                    default -> { }
                }
            }
            case "weapons" -> { if (slot == 22) openPlayer(p); }
            default -> { }
        }
    }

    private void giveTo(Player target, ItemStack item, String name) {
        java.util.Map<Integer, ItemStack> leftovers = target.getInventory().addItem(item);
        leftovers.values().forEach(i -> target.getWorld().dropItemNaturally(target.getLocation(), i));
        target.playSound(target.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
        target.sendMessage(Component.text(name + " granted by an admin.", NamedTextColor.GOLD));
    }

    private void give(Player p, ItemStack item, String name) {
        java.util.Map<Integer, ItemStack> leftovers = p.getInventory().addItem(item);
        leftovers.values().forEach(i -> p.getWorld().dropItemNaturally(p.getLocation(), i));
        p.sendMessage(Component.text(name + " granted.", NamedTextColor.GOLD));
        p.playSound(p.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
    }
}
