package me.riftborn;

import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class Items {
    private final RiftbornPlugin plugin;
    private final NamespacedKey type;
    private final NamespacedKey recipe;
    private final NamespacedKey upgradeRecipe;
    private final java.util.Map<String, NamespacedKey> weaponRecipes = new java.util.LinkedHashMap<>();

    public Items(RiftbornPlugin plugin) {
        this.plugin = plugin;
        type = new NamespacedKey(plugin, "item");
        recipe = new NamespacedKey(plugin, "reroll_core");
        upgradeRecipe = new NamespacedKey(plugin, "rift_upgrader");
        for (String id : List.of("void_reaver", "bloodfang", "stormbreaker", "soul_harvester", "rift_spear")) {
            weaponRecipes.put(id, new NamespacedKey(plugin, "weapon_" + id));
        }
    }

    /** The player's bound Rift focus. It is owner-tagged and cannot be traded or dropped. */
    public ItemStack riftFocus(Player owner) {
        Rift rift = plugin.data().rift(owner);
        int tier = plugin.data().tier(owner);
        String[] details = abilityDetails(rift, tier);
        ItemStack item = make(Material.AMETHYST_SHARD, "rift_focus", "✦ " + rift.title + " Rift ✦",
                rift.color, "YOUR BOUND RIFT FOCUS • TIER " + tier,
                "I — " + (tier == 2 ? "Ascendant I" : rift.first) + ": " + details[0],
                "II — " + (tier == 2 ? "Ascendant II" : rift.second) + ": " + details[1],
                "III — " + (tier == 2 ? "Ascendant III" : rift.ultimate) + ": " + details[2],
                "Triggers: OFFHAND • CROUCH + OFFHAND • CRITICAL HIT",
                "Passive: " + rift.passive,
                "Bound to you permanently • Cannot be dropped or stored by another player");
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "rift_owner"),
                PersistentDataType.STRING, owner.getUniqueId().toString());
        meta.setItemModel(new NamespacedKey(plugin, "rift_" + plugin.data().rift(owner).name().toLowerCase(java.util.Locale.ROOT)));
        item.setItemMeta(meta);
        return item;
    }

    private String[] abilityDetails(Rift r, int tier) {
        if (tier >= 2) return switch (r) {
            case EMBER, INFERNO -> new String[]{"Blazing dash that scorches every enemy in your path.", "Massive firestorm that burns and slows nearby enemies.", "Worldfire detonation: devastating area damage, knockback and buffs."};
            case TIDE, CRYSTAL, FROST -> new String[]{"Glacial surge that launches you and restores health.", "Freeze and crush enemies in a wide radius.", "Prismatic blizzard: heavy area damage, freeze, knockback and buffs."};
            case GALE, CELESTIAL, RIFT_GOD -> new String[]{"Ascend at extreme speed with a powerful aerial boost.", "Launch nearby enemies skyward with levitation.", "Skyfall cataclysm: massive area damage and a powerful defensive surge."};
            case STONE -> new String[]{"Gain extreme resistance and absorption.", "Smash the ground, launching and crippling nearby enemies.", "Titan collapse: huge area damage, knockback and defensive buffs."};
            case VOID, ARCANE, CHRONO, VOID_APOCALYPSE -> new String[]{"Blink through space and become briefly invisible.", "Trap nearby enemies in darkness and extreme slowness.", "Event horizon: crush a wide area with heavy damage and wither."};
            case STORM -> new String[]{"Overcharge yourself with extreme speed and strength.", "Call down lightning on enemies around you.", "Thunder god's judgement: massive storm damage and knockback."};
            case BLOOD -> new String[]{"Blood dash that heals you and empowers your attacks.", "Drain health from every nearby enemy.", "Crimson apocalypse: devastating damage, lifesteal and knockback."};
            case NATURE -> new String[]{"Regenerate rapidly and gain an absorption shield.", "Poison and root enemies in a wide area.", "Wildheart eruption: massive area damage and restorative power."};
            case SOUL -> new String[]{"Capture an aimed mob's soul; use again to release it.", "Blast enemies with wither and weakness.", "Capture or release a mob, depending on whether a soul is stored."};
        };
        return switch (r) {
            case EMBER -> new String[]{"Dash forward and ignite nearby enemies.", "Explode in a cinder nova that burns nearby enemies.", "Supernova: damage and ignite enemies in a large radius."};
            case TIDE -> new String[]{"Pull nearby enemies toward you.", "Heal yourself and gain absorption.", "Tsunami: blast enemies away and restore your health."};
            case GALE -> new String[]{"Launch yourself upward and forward.", "Lift nearby enemies with a cyclone.", "Tempest: launch enemies and empower your movement."};
            case STONE -> new String[]{"Gain resistance and absorption.", "Quake: damage and slow nearby enemies.", "Titan: crush nearby enemies and gain powerful buffs."};
            case VOID -> new String[]{"Blink forward through space.", "Darken and expose nearby enemies.", "Event Horizon: pull enemies inward and overwhelm them."};
            case STORM -> new String[]{"Gain speed and strength.", "Strike your aimed target with lightning.", "Thunderstorm: damage enemies and weaken them."};
            case FROST -> new String[]{"Fire an ice shard at the enemy you aim at.", "Freeze and slow nearby enemies.", "Absolute Zero: freeze enemies and slow them heavily."};
            case BLOOD -> new String[]{"Lunge forward and steal health on hit.", "Siphon health from nearby enemies.", "Crimson Feast: damage enemies and heal yourself."};
            case NATURE -> new String[]{"Snare an aimed enemy with poison and slowness.", "Restore health and clear fire from yourself.", "Wrath of the Wild: poison nearby enemies and regenerate."};
            case SOUL -> new String[]{"Fire a withering soul bolt at your target.", "Release a soul scream that weakens nearby enemies.", "Capture an aimed mob; use again to spawn it beside you."};
            case CELESTIAL -> new String[]{"Launch yourself forward and upward.", "Lift nearby enemies and reveal them.", "Solar Ascension: blast enemies and gain powerful buffs."};
            case ARCANE -> new String[]{"Fire an arcane bolt that weakens your target.", "Trap nearby enemies in a slowing rune field.", "Grand Arcanum: overwhelm enemies with arcane force."};
            case CRYSTAL -> new String[]{"Raise a crystal guard that grants resistance.", "Shatter nearby enemies with freezing damage.", "Prismatic Cataclysm: freeze, damage and repel enemies."};
            case INFERNO -> new String[]{"Magma dash that burns enemies in your path.", "Erupt and ignite enemies around you.", "Worldfire: burn enemies in a massive explosion."};
            case CHRONO -> new String[]{"Skip through time with speed and haste.", "Trap nearby enemies in temporal slowness.", "Timefracture: crush enemies in a time-bending blast."};
            case RIFT_GOD -> new String[]{"Divine riftstep empowers you and launches you forward.", "Godfall: strike nearby enemies and launch them.", "Creation Collapse: unleash a massive divine blast."};
            case VOID_APOCALYPSE -> new String[]{"Implode nearby enemies toward you.", "Rupture the area with wither and knockback.", "Endless Night: overwhelm a wide area with void power."};
        };
    }

    public boolean isRiftFocus(ItemStack item) {
        return "rift_focus".equals(idOf(item));
    }

    public boolean isRiftFocus(ItemStack item, Player owner) {
        if (!isRiftFocus(item) || !item.hasItemMeta()) return false;
        String id = item.getItemMeta().getPersistentDataContainer().get(
                new NamespacedKey(plugin, "rift_owner"), PersistentDataType.STRING);
        return owner.getUniqueId().toString().equals(id);
    }

    public boolean isHoldingRiftFocus(Player p) {
        return isRiftFocus(p.getInventory().getItemInMainHand(), p)
                || isRiftFocus(p.getInventory().getItemInOffHand(), p);
    }

    public void ensureRiftFocus(Player p) {
        for (ItemStack item : p.getInventory().getContents()) {
            if (isRiftFocus(item, p)) return;
        }
        ItemStack focus = riftFocus(p);
        int slot = 7;
        ItemStack existing = p.getInventory().getItem(slot);
        if (existing == null || existing.getType().isAir()) {
            p.getInventory().setItem(slot, focus);
            return;
        }
        java.util.Map<Integer, ItemStack> leftovers = p.getInventory().addItem(focus);
        if (!leftovers.isEmpty()) {
            // Never drop the bound focus: move it into the fixed Rift slot instead.
            p.getWorld().dropItemNaturally(p.getLocation(), existing);
            p.getInventory().setItem(slot, focus);
        }
    }

    public void refreshRiftFocus(Player p) {
        for (int i = 0; i < p.getInventory().getSize(); i++) {
            ItemStack item = p.getInventory().getItem(i);
            if (isRiftFocus(item, p)) p.getInventory().setItem(i, riftFocus(p));
        }
        ensureRiftFocus(p);
    }

    public ItemStack shard() {
        return make(Material.ECHO_SHARD, "shard", "Rift Shard", NamedTextColor.LIGHT_PURPLE,
                "Right-click to absorb");
    }

    public ItemStack core() {
        return make(Material.HEART_OF_THE_SEA, "core", "Rift Reroller", NamedTextColor.AQUA,
                "Right-click for a new Rift");
    }

    public ItemStack upgrader() {
        return make(Material.NETHER_STAR, "upgrader", "Rift Upgrader", NamedTextColor.GOLD,
                "Right-click to upgrade your Rift to Tier II");
    }

    public ItemStack weapon(String id) {
        return switch (id) {
            case "void_reaver" -> make(Material.NETHERITE_SWORD, "weapon_" + id, "Void Reaver", NamedTextColor.DARK_PURPLE,
                    "ABILITY I: Rift dash + void burst", "Trigger: Offhand bind", "ABILITY II: Singularity slash", "Trigger: Crouch + offhand bind", "ABILITY III: Rift fracture finisher", "Trigger: Crouch + hit a player or mob");
            case "bloodfang" -> make(Material.NETHERITE_SWORD, "weapon_" + id, "Bloodfang", NamedTextColor.DARK_RED,
                    "ABILITY I: Blood lunge + lifesteal", "Trigger: Offhand bind", "ABILITY II: Blood nova", "Trigger: Crouch + offhand bind", "ABILITY III: Crimson feast finisher", "Trigger: Crouch + hit a player or mob");
            case "stormbreaker" -> make(Material.NETHERITE_AXE, "weapon_" + id, "Stormbreaker", NamedTextColor.YELLOW,
                    "ABILITY I: Lightning slam", "Trigger: Offhand bind", "ABILITY II: Chain storm", "Trigger: Crouch + offhand bind", "ABILITY III: Thunder judgement finisher", "Trigger: Crouch + hit a player or mob");
            case "soul_harvester" -> make(Material.NETHERITE_HOE, "weapon_" + id, "Soul Harvester", NamedTextColor.AQUA,
                    "ABILITY I: Soul reap", "Trigger: Offhand bind", "ABILITY II: Soul burst", "Trigger: Crouch + offhand bind", "ABILITY III: Reaping finisher", "Trigger: Crouch + hit a player or mob");
            case "rift_spear" -> make(Material.TRIDENT, "weapon_" + id, "Astral Rift Spear", NamedTextColor.LIGHT_PURPLE,
                    "LEGENDARY SPEAR • custom rift-forged weapon", "Ability I: Starpiercer — piercing astral lunge", "Trigger: Offhand bind", "Ability II: Riftstorm — detonate a starfield", "Trigger: Crouch + offhand bind", "Ability III: Astral supernova finisher", "Trigger: Crouch + hit a player or mob", "Enchanted: Loyalty III • Impaling V • Unbreaking III");
            default -> make(Material.BARRIER, "unknown", "Unknown Weapon", NamedTextColor.RED, "Invalid weapon");
        };
    }

    public void discover(Player p) {
        p.discoverRecipe(recipe);
        p.discoverRecipe(upgradeRecipe);
        for (NamespacedKey key : weaponRecipes.values()) p.discoverRecipe(key);
    }

    private ItemStack make(Material m, String id, String name, NamedTextColor color, String... hints) {
        ItemStack item = new ItemStack(m);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.Arrays.stream(hints).map(hint -> Component.text(hint, NamedTextColor.GRAY)).toList());
        meta.setEnchantmentGlintOverride(true);
        String model = switch (id) {
            case "rift_focus" -> "rift_focus";
            case "weapon_void_reaver" -> "void_reaver";
            case "weapon_bloodfang" -> "bloodfang";
            case "weapon_stormbreaker" -> "stormbreaker";
            case "weapon_soul_harvester" -> "soul_harvester";
            case "weapon_rift_spear" -> "rift_spear";
            default -> null;
        };
        if (model != null) meta.setItemModel(new NamespacedKey(plugin, model));
        if (id.equals("weapon_rift_spear")) {
            meta.addEnchant(org.bukkit.enchantments.Enchantment.LOYALTY, 3, true);
            meta.addEnchant(org.bukkit.enchantments.Enchantment.IMPALING, 5, true);
            meta.addEnchant(org.bukkit.enchantments.Enchantment.UNBREAKING, 3, true);
        }
        meta.getPersistentDataContainer().set(type, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    public String idOf(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(type, PersistentDataType.STRING);
    }

    public void registerRecipe() {
        Bukkit.removeRecipe(recipe);
        Bukkit.removeRecipe(upgradeRecipe);
        for (NamespacedKey key : weaponRecipes.values()) Bukkit.removeRecipe(key);

        // Reroller: four Echo Shards, four Netherite Ingots and an End Crystal.
        ShapedRecipe r = new ShapedRecipe(recipe, core());
        r.shape("ENE", "NCN", "ENE");
        r.setIngredient('E', Material.ECHO_SHARD);
        r.setIngredient('N', Material.NETHERITE_INGOT);
        r.setIngredient('C', Material.END_CRYSTAL);
        Bukkit.addRecipe(r);

        // Upgrader: four Netherite Blocks, four Echo Shards and a Nether Star.
        ShapedRecipe u = new ShapedRecipe(upgradeRecipe, upgrader());
        u.shape("NEN", "ESE", "NEN");
        u.setIngredient('N', Material.NETHERITE_BLOCK);
        u.setIngredient('E', Material.ECHO_SHARD);
        u.setIngredient('S', Material.NETHER_STAR);
        Bukkit.addRecipe(u);

        // Every weapon has a separate, expensive recipe.
        addWeaponRecipe("void_reaver", new String[]{"ANA", "ECR", "ANA"},
                'A', Material.ANCIENT_DEBRIS, 'N', Material.NETHERITE_INGOT,
                'E', Material.ECHO_SHARD, 'C', Material.END_CRYSTAL, 'R', Material.RESPAWN_ANCHOR);
        addWeaponRecipe("bloodfang", new String[]{"BNA", "HSH", "ANB"},
                'B', Material.BEACON, 'N', Material.NETHERITE_INGOT,
                'A', Material.ANCIENT_DEBRIS, 'H', Material.HEART_OF_THE_SEA, 'S', Material.NETHER_STAR);
        addWeaponRecipe("stormbreaker", new String[]{"LNL", "CEC", "ANA"},
                'L', Material.LIGHTNING_ROD, 'N', Material.NETHERITE_BLOCK,
                'C', Material.END_CRYSTAL, 'E', Material.ECHO_SHARD, 'A', Material.ANCIENT_DEBRIS);
        addWeaponRecipe("soul_harvester", new String[]{"WAW", "ENE", "ASA"},
                'W', Material.WITHER_SKELETON_SKULL, 'A', Material.ANCIENT_DEBRIS,
                'E', Material.ECHO_SHARD, 'N', Material.NETHERITE_INGOT, 'S', Material.NETHER_STAR);
        addWeaponRecipe("rift_spear", new String[]{"AEC", " N ", " N "},
                'A', Material.NETHER_STAR, 'E', Material.ECHO_SHARD, 'C', Material.END_CRYSTAL,
                'N', Material.NETHERITE_INGOT);
    }

    private void addWeaponRecipe(String id, String[] shape, Object... ingredients) {
        ShapedRecipe r = new ShapedRecipe(weaponRecipes.get(id), weapon(id));
        r.shape(shape);
        for (int i = 0; i < ingredients.length; i += 2) {
            r.setIngredient((Character) ingredients[i], (Material) ingredients[i + 1]);
        }
        Bukkit.addRecipe(r);
    }

    public java.util.Map<String, NamespacedKey> weaponRecipes() {
        return java.util.Collections.unmodifiableMap(weaponRecipes);
    }
}
