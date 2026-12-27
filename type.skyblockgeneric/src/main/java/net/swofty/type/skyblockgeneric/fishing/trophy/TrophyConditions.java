package net.swofty.type.skyblockgeneric.fishing.trophy;

import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import org.jetbrains.annotations.Nullable;

public record TrophyConditions(
    @Nullable String regionId,
    int fishingLevel,
    long castDurationMs,
    double slugfishTimeReduction,
    String rodId,
    boolean rodEnchanted,
    @Nullable String baitId,
    double maxMana,
    double bobberDepth,
    double playerDistance,
    double sulphurOreDistance,
    double geyserDistance,
    boolean recentEruption
) {
    public boolean allow(TrophyFishDefinition fish) {
        if (fish.specialGoldenFish()) return false;
        if (!fish.regions().isEmpty() && !fish.regions().contains(regionId)) return false;
        if (fishingLevel < fish.requiredFishingLevel()) return false;
        if (castDurationMs < fish.minimumCastTimeMs() * (1 - slugfishTimeReduction)) return false;
        if (fish.requiredRodId() != null && !fish.requiredRodId().equals(rodId)) return false;
        if (fish.requiredBaitId() != null && !fish.requiredBaitId().equals(baitId)) return false;
        if (fish.requiresStarterRodWithoutEnchantments() && (rodEnchanted || !"STARTER_LAVA_ROD".equals(rodId))) return false;
        if (fish.minimumMana() != null && maxMana < fish.minimumMana()) return false;
        if (fish.minimumBobberDepth() != null && bobberDepth < fish.minimumBobberDepth()) return false;
        if (fish.maximumPlayerDistance() != null && playerDistance > fish.maximumPlayerDistance()) return false;
        if (fish.sulphurOreRadius() != null && sulphurOreDistance > fish.sulphurOreRadius()) return false;
        if (fish.geyserRadius() != null && geyserDistance > fish.geyserRadius()) return false;
        return !fish.requiresRecentEruption() || recentEruption;
    }

    public double baseChance(TrophyFishDefinition fish) {
        return "MANA_RAY".equals(fish.id()) ? maxMana / 1000 : fish.catchChance();
    }
}
