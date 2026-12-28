package net.swofty.type.skyblockgeneric.potion;

import lombok.Getter;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import org.jetbrains.annotations.Nullable;

/** Upgrades of the God Potion. End Portal Fumes only raise Overflow, which Soulflow does not give here yet. */
@Getter
public enum Mixin {
    ZOMBIE_BRAIN("Zombie Brain", ItemType.ZOMBIE_BRAIN_MIXIN, "Gain <c>+10 Ferocity<7>!"),
    SPIDER_EGG("Spider Egg", ItemType.SPIDER_EGG_MIXIN, "Gain <9>+15 Crit Damage<7>!"),
    WOLF_FUR("Wolf Fur", ItemType.WOLF_FUR_MIXIN, "Grants <b>+5 Magic Find <7>on <4>Slayer Bosses<7>."),
    END_PORTAL_FUMES("End Portal Fumes", ItemType.END_PORTAL_FUMES,
            "<3>⸎ Soulflow <7>conversions provide <3>+30% <7>more <3>Overflow<7>."),
    GABAGOEY("Gabagoey", ItemType.GABAGOEY_MIXIN, "Increases your <f>True Defense <7>by <a>5%<7>.");

    private final String displayName;
    private final ItemType item;
    private final String description;

    Mixin(String displayName, ItemType item, String description) {
        this.displayName = displayName;
        this.item = item;
        this.description = description;
    }

    public String itemName() {
        return this == END_PORTAL_FUMES ? displayName : displayName + " Mixin";
    }

    public ItemStatistics statistics(@Nullable LivingEntity enemy) {
        return switch (this) {
            case ZOMBIE_BRAIN -> ItemStatistics.builder().withBase(ItemStatistic.FEROCITY, 10D).build();
            case SPIDER_EGG -> ItemStatistics.builder().withBase(ItemStatistic.CRITICAL_DAMAGE, 15D).build();
            case WOLF_FUR -> enemy instanceof SlayerBossMob
                    ? ItemStatistics.builder().withBase(ItemStatistic.MAGIC_FIND, 5D).build() : ItemStatistics.empty();
            case GABAGOEY -> ItemStatistics.builder().withMultiplicativePercentage(ItemStatistic.TRUE_DEFENSE, 5D).build();
            case END_PORTAL_FUMES -> ItemStatistics.empty();
        };
    }

    public static @Nullable Mixin of(@Nullable ItemType type) {
        for (Mixin mixin : values()) {
            if (mixin.item == type) return mixin;
        }
        return null;
    }

    public static @Nullable Mixin fromName(String name) {
        for (Mixin mixin : values()) {
            if (mixin.name().equals(name)) return mixin;
        }
        return null;
    }
}
