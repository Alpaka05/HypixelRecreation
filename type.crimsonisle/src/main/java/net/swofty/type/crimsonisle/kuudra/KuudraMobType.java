package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import net.minestom.server.entity.EntityType;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;

import java.util.Locale;

/** Kuudra's minions with their figures per tier. The looks of the Follower, Berserker, Imp, Landmine and Slasher are not documented. */
@Getter
public enum KuudraMobType {
    FOLLOWER("Kuudra Follower", EntityType.HUSK, 4, 20, 110, new double[]{4.2, 6.5, 8.5, 10.5, 12.5}, 4_000, 5_000, 5_800, 7_000, 9_000),
    INFERNO_MAGMA_CUBE("Inferno Magma Cube", EntityType.MAGMA_CUBE, 6, 20, 120, new double[]{1, 1.25, 1.5, 2, 3}, 700, 1_000, 1_400, 2_200, 4_000),
    BERSERKER("Kuudra Berserker", EntityType.PIGLIN_BRUTE, 8, 20, 110, new double[]{3, 3.5, 4.5, 6.5, 10}, 2_000, 2_500, 3_200, 4_600, 7_000),
    EXPLOSIVE_IMP("Explosive Imp", EntityType.ENDERMITE, 6, 20, 120, new double[]{0.2, 0.3, 0.4, 0.5, 0.6}, 3_000, 4_000, 5_000, 6_000, 7_000),
    LANDMINE("Kuudra Landmine", EntityType.CREEPER, 3, 20, 120, new double[]{5, 7, 9, 9, 12}, 2_600, 3_000, 3_500, 5_000, 8_000),
    KNOCKER("Kuudra Knocker", EntityType.ZOMBIFIED_PIGLIN, 10, 20, 120, new double[]{2.2, 2.7, 3.2, 4, 5}, 5_000, 6_000, 7_200, 8_500, 12_000),
    WITHER_SENTRY("Wither Sentry", EntityType.WITHER_SKELETON, 10, 20, 120, new double[]{2, 4, 6, 9, 13}, 4_500, 5_500, 7_000, 8_500, 10_000),
    BLIGHT("Blight", EntityType.WITHER_SKELETON, 4, 120, 120, new double[]{4, 4.5, 5.5, 7, 9}, 4_500, 6_000, 7_000, 8_000, 10_000),
    WANDERING_BLAZE("Wandering Blaze", EntityType.BLAZE, 5, 20, 120, new double[]{4.5, 6, 7, 9, 12}, 800, 1_000, 1_100, 1_200, 1_300),
    DROPSHIP("Dropship", EntityType.GHAST, 150, 100, 500, new double[]{40, 60, 80, 100, 200}, 40, 40, 40, 40, 40),
    MAGMA_FOLLOWER("Magma Follower", EntityType.MAGMA_CUBE, 4, 20, 120, new double[]{5, 7.5, 10, 12.5, 15}, 70, 70, 70, 70, 70),
    OMEGAGMA("Omegagma", EntityType.MAGMA_CUBE, 100, 100, 500, new double[]{100, 200, 300, 400, 500}, 70, 70, 70, 70, 70),
    MAGMA_BACTERIA("Magma Bacteria", EntityType.MAGMA_CUBE, 15, 20, 120, new double[]{0, 0, 9.5, 12, 18}, 0, 0, 3_500, 10_000, 15_000),
    BLAZING_GOLEM("Blazing Golem", EntityType.IRON_GOLEM, 50, 200, 120, new double[]{2, 4, 6.5, 9, 13}, 6_500, 9_000, 11_000, 13_000, 17_000),
    SLASHER("Kuudra Slasher", EntityType.VINDICATOR, 20, 20, 120, new double[]{1, 1.5, 2.5, 5, 8}, 500, 600, 1_200, 2_000, 3_000),
    /** The health of a tentacle is not documented; it uses the figures of the Dropship and the Blazing Golem. */
    TENTACLE("Kuudra Tentacle", EntityType.MAGMA_CUBE, 0, 0, 0, new double[]{40, 60, 80, 100, 200}, 6_500, 9_000, 11_000, 13_000, 17_000);

    private final String displayName;
    private final EntityType entityType;
    private final int tokens;
    private final int coins;
    private final int combatXp;
    private final double[] millionHealth;
    private final double[] damage;

    KuudraMobType(String displayName, EntityType entityType, int tokens, int coins, int combatXp, double[] millionHealth, double... damage) {
        this.displayName = displayName;
        this.entityType = entityType;
        this.tokens = tokens;
        this.coins = coins;
        this.combatXp = combatXp;
        this.millionHealth = millionHealth;
        this.damage = damage;
    }

    public String mobId() {
        return displayName.toUpperCase(Locale.ROOT).replace(' ', '_');
    }

    public double health(KuudraTier tier) {
        return millionHealth[tier.ordinal()] * 1_000_000;
    }

    public double damage(KuudraTier tier) {
        return damage[tier.ordinal()];
    }

    public int coins(KuudraTier tier) {
        return coins + tier.ordinal() * (this == BLAZING_GOLEM ? 100 : this == BLIGHT ? 20 : 0);
    }

    public int combatXp(KuudraTier tier) {
        boolean scales = this == BLAZING_GOLEM || this == FOLLOWER || this == BERSERKER;
        return combatXp + (scales ? tier.ordinal() * 5 : 0);
    }

    public boolean isLarge() {
        return this == TENTACLE || this == DROPSHIP || this == OMEGAGMA;
    }
}
