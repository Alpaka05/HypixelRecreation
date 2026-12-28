package net.swofty.type.skyblockgeneric.item.upgrade;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

/** The short buff of a Power Scroll, given whenever the right click ability of its item is used. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PowerScrolls {
    private static final long DURATION_MS = 5000;
    private static final float SAPPHIRE_MANA = 5;
    private static final String SAPPHIRE_COOLDOWN = "SAPPHIRE_POWER_SCROLL";

    public static void trigger(SkyBlockPlayer player, SkyBlockItem item) {
        switch (ItemModifier.appliedOf(item, ItemModifier.Group.POWER_SCROLL)) {
            case RUBY_POWER_SCROLL -> {
                if (!player.getStatistics().hasActiveStatistic(displayName(ItemModifier.RUBY_POWER_SCROLL))) {
                    boost(player, ItemModifier.RUBY_POWER_SCROLL, ItemStatistic.HEALTH_REGENERATION, 10);
                }
            }
            case SAPPHIRE_POWER_SCROLL -> {
                if (player.getAbilityHandler().getBuff(SAPPHIRE_COOLDOWN) > 0) return;
                player.getAbilityHandler().setBuff(SAPPHIRE_COOLDOWN, 1, DURATION_MS);
                player.setMana(Math.min(player.getMaxMana(), player.getMana() + SAPPHIRE_MANA));
            }
            case JASPER_POWER_SCROLL -> boost(player, ItemModifier.JASPER_POWER_SCROLL, ItemStatistic.STRENGTH, 10);
            case AMETHYST_POWER_SCROLL -> boost(player, ItemModifier.AMETHYST_POWER_SCROLL, ItemStatistic.DEFENSE, 10);
            case AMBER_POWER_SCROLL -> boost(player, ItemModifier.AMBER_POWER_SCROLL, ItemStatistic.MINING_SPEED, 30);
            case OPAL_POWER_SCROLL -> boost(player, ItemModifier.OPAL_POWER_SCROLL, ItemStatistic.TRUE_DEFENSE, 10);
            case null, default -> {
            }
        }
    }

    private static void boost(SkyBlockPlayer player, ItemModifier scroll, ItemStatistic statistic, double amount) {
        player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(ItemStatistics.builder().withBase(statistic, amount).build())
                .withExpirationInMs(DURATION_MS)
                .withDisplayName(displayName(scroll))
                .build());
    }

    private static String displayName(ItemModifier scroll) {
        return scroll.getItem().getDisplayName();
    }
}
