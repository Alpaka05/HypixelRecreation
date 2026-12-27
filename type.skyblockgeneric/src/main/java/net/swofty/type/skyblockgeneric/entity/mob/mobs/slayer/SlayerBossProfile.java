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
        return isAtonedHorror() ? bossName() : bossName() + " " + tier.tier().numeral();
    }

    /** The name without a tier; tier V of the Zombie slayer goes by its own name and shows no numeral. */
    public String bossName() {
        return isAtonedHorror() ? "Atoned Horror" : type.displayName();
    }

    public boolean isAtonedHorror() {
        return type == SlayerType.REVENANT_HORROR && tier.tier() == SlayerTier.V;
    }

    public ItemStatistics asBaseStatistics() {
        return ItemStatistics.builder()
            .withBase(ItemStatistic.HEALTH, tier.bossHealth())
            .withBase(ItemStatistic.DAMAGE, tier.bossDamage())
            .withBase(ItemStatistic.SPEED, tier.bossSpeed())
            .build();
    }

    public OtherLoot asOtherLoot() {
        return new OtherLoot(tier.requiredCombatXp(), 0, Math.max(1, tier.slayerXp() / 5));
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
