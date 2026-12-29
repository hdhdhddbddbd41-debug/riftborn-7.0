package me.riftborn;

import net.kyori.adventure.text.format.NamedTextColor;

public enum Rift {
    EMBER("Ember", NamedTextColor.GOLD, "Flame Dash", 12, "Cinder Nova", 40, "Supernova", 180, "Fire immunity"),
    TIDE("Tide", NamedTextColor.AQUA, "Riptide Pull", 15, "Healing Surge", 45, "Tsunami", 180, "Water breathing and fast swimming"),
    GALE("Gale", NamedTextColor.WHITE, "Updraft", 10, "Cyclone", 35, "Tempest", 150, "No fall damage"),
    STONE("Stone", NamedTextColor.GRAY, "Bulwark", 25, "Quake", 40, "Titan", 180, "Resistance while sneaking"),
    VOID("Void", NamedTextColor.DARK_PURPLE, "Blink", 10, "Blackout", 45, "Event Horizon", 180, "Invisible while sneaking"),
    STORM("Storm", NamedTextColor.YELLOW, "Overdrive", 25, "Skyfall", 40, "Thunderstorm", 180, "Speed"),
    FROST("Frost", NamedTextColor.BLUE, "Ice Shard", 10, "Frost Nova", 40, "Absolute Zero", 180, "Freeze immunity, attackers are slowed"),
    BLOOD("Blood", NamedTextColor.DARK_RED, "Lunge", 12, "Siphon", 40, "Crimson Feast", 180, "Melee hits heal you"),
    NATURE("Nature", NamedTextColor.GREEN, "Vine Snare", 15, "Bloom", 45, "Wrath of the Wild", 180, "Regeneration on grass and moss"),
    SOUL("Soul", NamedTextColor.DARK_AQUA, "Wither Bolt", 12, "Soul Scream", 40, "Reaping", 180, "Night vision"),
    CELESTIAL("Celestial", NamedTextColor.YELLOW, "Starfall", 12, "Astral Chains", 38, "Solar Ascension", 170, "Slow falling and night vision"),
    ARCANE("Arcane", NamedTextColor.LIGHT_PURPLE, "Arcane Bolt", 10, "Rune Prison", 36, "Grand Arcanum", 165, "Faster experience gain"),
    CRYSTAL("Crystal", NamedTextColor.AQUA, "Prism Lance", 11, "Shatterfield", 38, "Prismatic Cataclysm", 170, "Resistance while above half health"),
    INFERNO("Inferno", NamedTextColor.RED, "Magma Surge", 11, "Eruption", 38, "Worldfire", 170, "Fire resistance"),
    CHRONO("Chrono", NamedTextColor.GOLD, "Time Skip", 14, "Temporal Snare", 42, "Timefracture", 180, "Speed and haste"),
    RIFT_GOD("Rift God", NamedTextColor.DARK_PURPLE, "Divine Riftstep", 10, "Godfall", 35, "Creation Collapse", 150, "Strength, resistance and regeneration"),
    VOID_APOCALYPSE("Void Apocalypse", NamedTextColor.BLACK, "Event Implosion", 10, "World Rupture", 35, "Endless Night", 150, "Darkness aura and resistance");

    public final String title, first, second, ultimate, passive;
    public final NamedTextColor color;
    public final int firstCooldown, secondCooldown, ultimateCooldown;

    Rift(String title, NamedTextColor color, String first, int firstCooldown,
         String second, int secondCooldown, String ultimate, int ultimateCooldown, String passive) {
        this.title = title;
        this.color = color;
        this.first = first;
        this.firstCooldown = firstCooldown;
        this.second = second;
        this.secondCooldown = secondCooldown;
        this.ultimate = ultimate;
        this.ultimateCooldown = ultimateCooldown;
        this.passive = passive;
    }
}
