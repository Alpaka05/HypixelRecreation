package net.swofty.type.skyblockgeneric.loottable;

import lombok.Getter;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.seasonal.spooky.CandyDrops;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;


@Getter
public enum LootAffector {

    MAGIC_FIND((player, original, mob) -> {
        if (mob != null) {
            return original + (original * player.getStatistics().allStatistics(player, mob).getOverall(ItemStatistic.MAGIC_FIND) * 0.01);
        } else {
            return original + (original * player.getStatistics().allStatistics().getOverall(ItemStatistic.MAGIC_FIND) * 0.01);
        }
    }),

    PET_LUCK((player, original, mob) -> {
        if (mob != null) {
            return original + (original * player.getStatistics().allStatistics(player, mob).getOverall(ItemStatistic.PET_LUCK) * 0.01);
        } else {
            return original + (original * player.getStatistics().allStatistics().getOverall(ItemStatistic.PET_LUCK) * 0.01);
        }
    }),

    CANDY((player, original, mob) -> original * CandyDrops.chanceMultiplier(player));

    private final LootAffectorFunction affector;

    LootAffector(LootAffectorFunction affector) {
        this.affector = affector;
    }

    public double apply(SkyBlockPlayer player, double original) {
        return affector.apply(player, original, null);
    }

    public double apply(SkyBlockPlayer player, double original, LivingEntity mob) {
        return affector.apply(player, original, mob);
    }

    @FunctionalInterface
    public interface LootAffectorFunction {
        double apply(SkyBlockPlayer player, double original, LivingEntity mob);
    }
}
