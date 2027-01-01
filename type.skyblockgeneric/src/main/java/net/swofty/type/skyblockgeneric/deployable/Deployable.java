package net.swofty.type.skyblockgeneric.deployable;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;

/** Lanterns, Power Orbs and flares, worst to best: a player only profits from the best one in reach. */
@Getter
public enum Deployable {
    MITHRIL_LANTERN("Mithril Lantern", "<a>", "d2a6952d13acf631ce1bebaa0815fcf8a57f66fff69ba51599a936a1160b615b", 5, ItemStatistics.builder()
            .withBase(ItemStatistic.MINING_SPEED, 40D).withBase(ItemStatistic.MINING_FORTUNE, 10D)),
    TITANIUM_LANTERN("Titanium Lantern", "<9>", "df46eb02f6860f276f3b0157752a6adca6fc443c28e1e9e41ed2dcf304288210", 5, ItemStatistics.builder()
            .withBase(ItemStatistic.MINING_SPEED, 60D).withBase(ItemStatistic.MINING_FORTUNE, 15D)
            .withBase(ItemStatistic.HEAT_RESISTANCE, 5D)),
    GLACITE_LANTERN("Glacite Lantern", "<5>", "e75c66c2a8f92762da538bf349d207f813028cc1fa56527e20a494fc85b30734", 5, ItemStatistics.builder()
            .withBase(ItemStatistic.MINING_SPEED, 80D).withBase(ItemStatistic.MINING_FORTUNE, 20D)
            .withBase(ItemStatistic.HEAT_RESISTANCE, 10D).withBase(ItemStatistic.COLD_RESISTANCE, 5D)),
    WILL_O_WISP("Will-o'-wisp", "<6>", "6ec1a6957f02a4258e64dc7c520463d92647888499845d784ef0e7abe8f38402", 10, ItemStatistics.builder()
            .withBase(ItemStatistic.MINING_SPEED, 100D).withBase(ItemStatistic.MINING_FORTUNE, 25D)
            .withBase(ItemStatistic.HEAT_RESISTANCE, 20D).withBase(ItemStatistic.COLD_RESISTANCE, 10D)
            .withBase(ItemStatistic.GEMSTONE_SPREAD, 2.5D)),
    RADIANT_POWER_ORB("Radiant", "<a>", "c94d0a068ea50a9de2cef23a92bca4b3678d12ca8a1815d13beac94dfd557125",
            18, 0, 30, 15, ItemStatistics.builder().withBase(ItemStatistic.HEALTH_REGENERATION, 25D)),
    WARNING_FLARE("Warning Flare", "<a>", "22e2bf6c1ec330247927ba63479e5872ac66b06903c86c82b52dac9f1c971458",
            0, 30, ItemStatistics.builder().withBase(ItemStatistic.VITALITY, 10D)
            .withBase(ItemStatistic.TRUE_DEFENSE, 10D)),
    MANA_FLUX_POWER_ORB("Mana Flux", "<9>", "82ada1c7fcc8cf35defeb944a4f8ffa9a9d260560fc7f5f5826de8085435967c",
            18, 0.5, 40, 20, ItemStatistics.builder().withBase(ItemStatistic.HEALTH_REGENERATION, 50D)
            .withBase(ItemStatistic.STRENGTH, 10D)),
    ALERT_FLARE("Alert Flare", "<9>", "9d2bf9864720d87fd06b84efa80b795c48ed539b16523c3b1f1990b40c003f6b",
            0.5, 40, ItemStatistics.builder().withBase(ItemStatistic.VITALITY, 15D)
            .withBase(ItemStatistic.TRUE_DEFENSE, 20D).withBase(ItemStatistic.FEROCITY, 10D)),
    OVERFLUX_POWER_ORB("Overflux", "<5>", "20de5e8974940375934d32f71c91ad2d5728d38e51647dcc8f39206c099a54c2",
            18, 1, 50, 25, ItemStatistics.builder().withBase(ItemStatistic.HEALTH_REGENERATION, 100D)
            .withBase(ItemStatistic.STRENGTH, 25D)),
    SOS_FLARE("SOS Flare", "<5>", "c0062cc98ebda72a6a4b89783adcef2815b483a01d73ea87b3df76072a89d13b",
            1.25, 50, ItemStatistics.builder().withBase(ItemStatistic.VITALITY, 25D)
            .withBase(ItemStatistic.TRUE_DEFENSE, 30D).withBase(ItemStatistic.FEROCITY, 10D)
            .withBase(ItemStatistic.BONUS_ATTACK_SPEED, 5D)),
    PLASMAFLUX_POWER_ORB("Plasmaflux", "<6>", "83ed4ce23933e66e04df16070644f7599eeb55307f7eafe8d92f40fb3520863c",
            20, 1.25, 60, 30, ItemStatistics.builder().withBase(ItemStatistic.HEALTH_REGENERATION, 125D)
            .withBase(ItemStatistic.STRENGTH, 35D));

    private final String displayName;
    private final String color;
    private final String texture;
    private final boolean flare;
    private final int range;
    private final int seconds;
    private final int maxPlayers;
    /** Share of the base mana regeneration that comes on top. */
    private final double manaRegeneration;
    private final int healing;
    private final int healingOthers;
    private final ItemStatistics statistics;

    Deployable(String displayName, String color, String texture, int range, double manaRegeneration,
               int healing, int healingOthers, ItemStatistics.Builder statistics) {
        this(displayName, color, texture, false, range, 60, 5, manaRegeneration, healing, healingOthers, statistics);
    }

    Deployable(String displayName, String color, String texture, int maxPlayers, ItemStatistics.Builder statistics) {
        this(displayName, color, texture, false, 30, 300, maxPlayers, 0, 0, 0, statistics);
    }

    Deployable(String displayName, String color, String texture, double manaRegeneration, int healing,
               ItemStatistics.Builder statistics) {
        this(displayName, color, texture, true, 40, 180, 8, manaRegeneration, healing, healing, statistics);
    }

    Deployable(String displayName, String color, String texture, boolean flare, int range, int seconds, int maxPlayers,
               double manaRegeneration, int healing, int healingOthers, ItemStatistics.Builder statistics) {
        this.displayName = displayName;
        this.color = color;
        this.texture = texture;
        this.flare = flare;
        this.range = range;
        this.seconds = seconds;
        this.maxPlayers = maxPlayers;
        this.manaRegeneration = manaRegeneration;
        this.healing = healing;
        this.healingOthers = healingOthers;
        this.statistics = statistics.build();
    }

    public boolean isMining() {
        return !flare && healing == 0;
    }

    public ItemType item() {
        return ItemType.valueOf(name());
    }
}
