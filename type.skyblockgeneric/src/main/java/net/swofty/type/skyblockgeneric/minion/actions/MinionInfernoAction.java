package net.swofty.type.skyblockgeneric.minion.actions;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs.MobMinionBlaze;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.InfernoFuelComponent;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class MinionInfernoAction extends MinionKillMobAction {
    private static final double SPECIALTY_CHANCE = 0.8;
    private static final double CHILI_PEPPER_CHANCE = 1 / 156D;
    private static final Map<ItemType, Double> UNIQUE_DROPS = Map.of(
            ItemType.INFERNO_VERTEX, 1 / 16_364D,
            ItemType.INFERNO_APEX, 1 / 1_570_909D,
            ItemType.REAPER_PEPPER, 1 / 458_182D,
            ItemType.GABAGOOL_THE_FISH, 1 / 3_927_273D
    );
    private static final double EYEDROPS_BONUS = 1.3;
    private static final int APEX_MINION_TIER = 10;

    public MinionInfernoAction() {
        super(MobMinionBlaze::new);
    }

    @Override
    public @NotNull Map<ItemType, Integer> rollDrops() {
        return new EnumMap<>(Map.of(ItemType.CRUDE_GABAGOOL, 1));
    }

    @Override
    public @NotNull Map<ItemType, Integer> rollDrops(IslandMinionData.IslandMinion minion, @Nullable ItemType activeFuel, long time) {
        InfernoFuelComponent fuel = InfernoFuelComponent.of(activeFuel);
        if (fuel == null) return rollDrops();

        ThreadLocalRandom random = ThreadLocalRandom.current();
        Map<ItemType, Integer> drops = random.nextDouble() < SPECIALTY_CHANCE
                ? new EnumMap<>(Map.of(fuel.getSpecialty(), random.nextInt(fuel.getMinimumAmount(), fuel.getMaximumAmount() + 1)))
                : rollDrops();
        if (!fuel.isHypergolic()) return drops;

        if (random.nextDouble() < CHILI_PEPPER_CHANCE) drops.merge(ItemType.CHILI_PEPPER, 1, Integer::sum);
        double bonus = time < minion.getEyedropsUntil() ? EYEDROPS_BONUS : 1;
        UNIQUE_DROPS.forEach((drop, chance) -> {
            if (random.nextDouble() >= chance * bonus) return;
            boolean doubled = drop == ItemType.INFERNO_APEX && minion.getTier() >= APEX_MINION_TIER;
            drops.merge(drop, doubled ? 2 : 1, Integer::sum);
        });
        return drops;
    }

    /** The unique drops are far too rare to be drawn from a sample of harvests. */
    @Override
    public boolean canBeSampled() {
        return false;
    }
}
