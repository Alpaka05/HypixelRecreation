package net.swofty.type.galatea;

import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.campfire.CampfireTrial;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;

import java.util.Map;

public class TrialOfBlueFlames {
    public static final CampfireTrial TRIAL = CampfireTrial.builder()
            .name("Trial of Blue Flames")
            .color("<3>")
            .damagePerSecond(new int[]{
                    25, 35, 50, 70, 100, 135, 180, 250, 350, 480, 650, 900, 1_250, 1_725, 2_400, 3_300, 4_550, 6_300, 8_700,
                    12_000, 16_500, 22_800, 31_500, 43_500, 60_000, 83_000, 115_000, 160_000, 220_000, 300_000
            })
            .campfire(Block.SOUL_CAMPFIRE)
            .level(() -> SkyBlockDataHandler.Data.TRIAL_OF_BLUE_FLAMES_LEVEL)
            .badgePrefix("SOUL_CAMPFIRE_TALISMAN_")
            .rarityUpgrades(Map.of(
                    Rarity.UNCOMMON, Map.entry(ItemType.ENCHANTED_FIG_LOG, 64),
                    Rarity.RARE, Map.entry(ItemType.ENCHANTED_FIG_LOG, 256),
                    Rarity.EPIC, Map.entry(ItemType.ENCHANTED_MANGROVE_LOG, 256),
                    Rarity.LEGENDARY, Map.entry(ItemType.ENCHANTED_MANGROVE_LOG, 512)))
            .unlocked(_ -> true)
            .onComplete((_, _) -> {
            })
            .build();
}
