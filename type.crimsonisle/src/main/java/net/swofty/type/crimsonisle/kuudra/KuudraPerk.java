package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;

/** The tiered perks of the Perk Menu. They last for one fight and belong to one route each. */
@Getter
public enum KuudraPerk {
    ACCELERATED_SHOT(Route.CANNONEER, "Accelerated Shot", Material.FEATHER, 12, Costs.CHEAP, "{}% faster", 0,
            "Increase the speed your cannonballs fly through the air towards their target!", 20, 40, 60, 80, 100, 120, 140),
    BLAST_RADIUS(Route.CANNONEER, "Blast Radius", Material.TNT, 13, Costs.NORMAL, "+{} blocks", 0,
            "Increase the damage radius of your cannonball explosion, allowing you to hit more targets at once!", 1, 2, 3, 3.5, 4, 4.5, 5.5),
    CANNON_PROFICIENCY(Route.CANNONEER, "Cannon Proficiency", Material.BLAZE_POWDER, 14, Costs.EXPENSIVE, "{}% Max HP", 1,
            "Increases the damage dealt of every cannonball shot. Cannon deals % Max HP damage on hit.", 1.8, 2.1, 2.5, 3, 3.4, 3.7, 4),
    MULTI_SHOT(Route.CANNONEER, "Multi-Shot", Material.FIRE_CHARGE, 21, Costs.MULTI_SHOT, "{} cannonballs", 1,
            "Increases the total amount of cannonballs shot out of your cannon each shot!", 2, 3, 4, 5, 6),
    RAPID_FIRE(Route.CANNONEER, "Rapid Fire", Material.NETHER_STAR, 22, Costs.CHEAP, "{} second cooldown", 0.8,
            "Decreases the cooldown between cannon shots, allowing you to shoot more rapidly!", 0.7, 0.6, 0.5, 0.4, 0.3),
    STEADY_AIM(Route.CANNONEER, "Steady Aim", Material.TARGET, 23, Costs.NORMAL, "+{}% damage", 0,
            "Increases the Ballista damage dealt to Kuudra.", 5, 7.5, 10, 12.5, 15, 20, 25),

    SWEEPING_EDGE(Route.CROWD_CONTROL, "Sweeping Edge", Material.DIAMOND_SWORD, 12, Costs.NORMAL, "{}% damage", 0,
            "Strike all nearby enemies in a 5 block radius for a percentage of the damage dealt to your target!", 1, 2, 4, 6, 8, 10),
    FREEZING_TOUCH(Route.CROWD_CONTROL, "Freezing Touch", Material.PACKED_ICE, 13, Costs.CHEAP, "{}% chance on kill", 0,
            "Have a chance to freeze all nearby enemies in an 8 block radius in place for 4 seconds when you kill an enemy!", 2.5, 5, 7.5, 10, 15),
    BONUS_DAMAGE(Route.CROWD_CONTROL, "Bonus Damage", Material.EMERALD, 14, Costs.EXPENSIVE, "{}% bonus damage", 0,
            "Increase your damage dealt against all of Kuudra's minions.", 10, 20, 40, 60, 80, 100),
    ANTIBIOTIC(Route.CROWD_CONTROL, "Antibiotic", Material.POTION, 21, Costs.NORMAL, "-{}% damage and knockback", 0,
            "Decrease damage and knockback taken from Magma Bacteria while in Kuudra's stomach.", 30, 45, 60, 75, 90),
    BLIGHT_SLAYER(Route.CROWD_CONTROL, "Blight Slayer", Material.WITHER_SKELETON_SKULL, 22, Costs.EXPENSIVE, "{}% regular damage", 0,
            "Gain the ability to deal reduced damage to Blights during their immunity (red) phase!", 30, 45, 60, 75, 90),

    STEADY_HANDS(Route.SPECIALIST, "Steady Hands", Material.CHEST, 12, Costs.CHEAP, "+{}% collecting speed", 0,
            "Increase how fast you can retrieve Elle's supplies from the lava.", 10, 15, 25, 35, 50, 65, 75),
    BALLISTA_MECHANIC(Route.SPECIALIST, "Ballista Mechanic", Material.CRAFTING_TABLE, 13, Costs.NORMAL, "+{}% building speed", 0,
            "Increase how fast you build Elle's Ballista.", 10, 25, 50, 75, 100),
    BOMBERMAN(Route.SPECIALIST, "Bomberman", Material.GUNPOWDER, 14, Costs.NORMAL, "+{}% chunk damage", 0,
            "Chunks deal more damage to Kuudra and increase the submerge counter more.", 10, 20, 30, 40, 50),
    MINING_FRENZY(Route.SPECIALIST, "Mining Frenzy", Material.DIAMOND_PICKAXE, 22, Costs.NORMAL, "+{}% speed", 0,
            "Mine faster and deal more damage to Kuudra's stomach orbs!", 20, 30, 40, 50, 60, 70, 80),

    HEALING_AURA(Route.SUPPORT, "Healing Aura", Material.GLISTERING_MELON_SLICE, 12, Costs.CHEAP, "+{}% HP/s", 0,
            "Passively heal all teammates in an 8 block radius around you.", 2.5, 5, 7.5, 9, 12, 15),
    MANA_AURA(Route.SUPPORT, "Mana Aura", Material.LAPIS_LAZULI, 13, Costs.NORMAL, "+{}% Mana/s", 0,
            "Passively increase the mana regen of all teammates in a 35 block radius around you.", 25, 50, 75, 100, 125, 150, 175),
    PROTECTIVE_AURA(Route.SUPPORT, "Protective Aura", Material.GOLDEN_CHESTPLATE, 14, Costs.NORMAL, "{}% damage reduction", 0,
            "Reduce the amount of damage your teammates take when they are within a 20 block radius of you!", 5, 10, 15, 20, 25, 30),
    FASTER_RESPAWN(Route.SUPPORT, "Faster Respawn", Material.CLOCK, 21, Costs.NORMAL, "-{}%", 0,
            "Reduce the length of the respawn timer for all teammates when they die.", 5, 10, 15, 20, 25);

    private final Route route;
    private final String displayName;
    private final Material icon;
    private final int slot;
    private final int[] costs;
    private final String effect;
    private final double base;
    private final String description;
    private final double[] values;

    KuudraPerk(Route route, String displayName, Material icon, int slot, int[] costs, String effect, double base,
               String description, double... values) {
        this.route = route;
        this.displayName = displayName;
        this.icon = icon;
        this.slot = slot;
        this.costs = costs;
        this.effect = effect;
        this.base = base;
        this.description = description;
        this.values = values;
    }

    /** The value at a level, 0 being the state without the perk. */
    public double value(int level) {
        return level == 0 ? base : values[level - 1];
    }

    public int maxLevel() {
        return values.length;
    }

    /** What the next level costs for a player at {@code level}. */
    public int cost(int level) {
        return costs[level];
    }

    @Getter
    @RequiredArgsConstructor
    public enum Route {
        CANNONEER("Cannoneer", "<6>", Material.DISPENSER, 10,
                "Harness and master the power of the cannon, specialised for clearing out flying enemies and kraken tentacles!"),
        CROWD_CONTROL("Crowd Control", "<d>", Material.GOLDEN_CHESTPLATE, 12,
                "Perfect your ability to control and clear out the masses of enemies attacking you!"),
        SPECIALIST("Specialist", "<c>", Material.DIAMOND_SWORD, 14,
                "Specialise and focus on mastering the tasks needed to take down the beast himself!"),
        SUPPORT("Support", "<a>", Material.GOLDEN_APPLE, 16,
                "The anchor of the group, keep you and your teammates alive as you strive to complete your goal!");

        public static final int COST = 50;

        private final String displayName;
        private final String color;
        private final Material icon;
        private final int slot;
        private final String description;
    }

    private static final class Costs {
        private static final int[] CHEAP = {50, 100, 150, 200, 250, 300, 350};
        private static final int[] NORMAL = {80, 160, 240, 320, 400, 480, 560};
        private static final int[] EXPENSIVE = {160, 240, 340, 420, 520, 600, 680};
        private static final int[] MULTI_SHOT = {180, 270, 380, 470, 580};
    }
}
