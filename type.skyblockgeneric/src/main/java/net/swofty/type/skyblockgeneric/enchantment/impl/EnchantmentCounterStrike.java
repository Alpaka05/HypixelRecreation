package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class EnchantmentCounterStrike extends StandardEnchantment {
    private static final int DEFENSE = 10;
    private static final long DURATION_MS = 7_000;
    private static final Tag<List<UUID>> HIT_PLAYERS = Tag.UUID("counter_strike_hits").list().defaultValue(List.of());

    public EnchantmentCounterStrike() {
        super(5, new int[]{100}, List.of(EnchantItemGroups.CHESTPLATE),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 5, 5),
                new EnchantmentSource("Mage Outlaw", 5, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Gain <a>+" + DEFENSE + " <stat:defense> <7>for <a>7s <7>on the first hit from an enemy.";
    }

    /** Only the first hit each enemy lands on a player counts. */
    public static void onHit(SkyBlockPlayer player, SkyBlockMob mob) {
        List<UUID> known = mob.getTag(HIT_PLAYERS);
        if (known.contains(player.getUuid())) return;
        List<UUID> hitPlayers = new ArrayList<>(known);
        hitPlayers.add(player.getUuid());
        mob.setTag(HIT_PLAYERS, hitPlayers);
        player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(base(ItemStatistic.DEFENSE, DEFENSE))
                .withDisplayName("Counter-Strike")
                .withDisplayColor("<a>")
                .withExpirationInMs(DURATION_MS)
                .build());
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 22;
    }
}
