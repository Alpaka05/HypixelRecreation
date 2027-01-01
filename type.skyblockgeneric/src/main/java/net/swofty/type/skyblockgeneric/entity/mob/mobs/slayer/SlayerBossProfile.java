package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer;

import net.kyori.adventure.key.Key;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;

import java.util.List;
import java.util.Optional;

public record SlayerBossProfile(
    SlayerType type,
    SlayerTierDefinition tier,
    List<MobType> mobTypes,
    EntityType entityType
) {
    public String id() {
        return type.name() + "_" + tier.tier().name();
    }

    public String displayName() {
        return hasOwnName() ? bossName() : bossName() + " " + tier.tier().numeral();
    }

    /** The name without a tier; tier V of the Zombie and the Wolf slayer go by their own names and show no numeral. */
    public String bossName() {
        if (isAtonedHorror()) {
            return "Atoned Horror";
        }
        return isPackmasterSoul() ? "Packmaster Soul" : type.displayName();
    }

    public boolean hasOwnName() {
        return isAtonedHorror() || isPackmasterSoul();
    }

    public boolean isAtonedHorror() {
        return type == SlayerType.REVENANT_HORROR && tier.tier() == SlayerTier.V;
    }

    public boolean isPackmasterSoul() {
        return type == SlayerType.SVEN_PACKMASTER && tier.tier() == SlayerTier.V;
    }

    public ItemStatistics asBaseStatistics() {
        return ItemStatistics.builder()
            .withBase(ItemStatistic.HEALTH, tier.bossHealth())
            .withBase(ItemStatistic.DAMAGE, tier.bossDamage())
            .withBase(ItemStatistic.SPEED, tier.bossSpeed())
            .build();
    }

    public OtherLoot asOtherLoot() {
        return new OtherLoot(5, 1, 1);
    }

    public SkyBlockLootTable asLootTable() {
        Optional<ItemType> item = tier.tokenItem();
        if (item.isEmpty() || tier.tokenDrops() <= 0) {
            return null;
        }

        return new SkyBlockLootTable(Key.key("skyblock", "slayer/" + type.name().toLowerCase()
                + "/" + tier.tier().name().toLowerCase())) {
            @Override
            public List<LootRecord> getLootTable() {
                return List.of(new LootRecord(item.get(),
                    makeAmountBetween(tier.tokenDrops(), Math.max(tier.tokenDrops(), tier.tokenDropsMax())), 100,
                    BestiaryDropRarity.COMMON));
            }

            @Override
            public CalculationMode getCalculationMode() {
                return CalculationMode.CALCULATE_INDIVIDUAL;
            }
        };
    }
}
