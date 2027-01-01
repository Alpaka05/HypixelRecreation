package net.swofty.type.skyblockgeneric.potion;

import net.swofty.type.generic.HypixelConst;
import net.swofty.commons.ServerType;
import lombok.Getter;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import org.jetbrains.annotations.Nullable;

/** Upgrades of the God Potion. Those without statistics are asked for with {@link ActiveEffectService#hasMixin}. */
@Getter
public enum Mixin {
    ZOMBIE_BRAIN("Zombie Brain", ItemType.ZOMBIE_BRAIN_MIXIN, "Gain <c>+10 Ferocity<7>!"),
    SPIDER_EGG("Spider Egg", ItemType.SPIDER_EGG_MIXIN, "Gain <9>+15 Crit Damage<7>!"),
    WOLF_FUR("Wolf Fur", ItemType.WOLF_FUR_MIXIN, "Grants <b>+5 Magic Find <7>on <4>Slayer Bosses<7>."),
    END_PORTAL_FUMES("End Portal Fumes", ItemType.END_PORTAL_FUMES,
            "<3>⸎ Soulflow <7>conversions provide <3>+30% <7>more <3>Overflow<7>."),
    GABAGOEY("Gabagoey", ItemType.GABAGOEY_MIXIN, "Increases your <f>True Defense <7>by <a>5%<7>."),
    HOT_CHOCOLATE("Hot Chocolate", ItemType.HOT_CHOCOLATE_MIXIN,
            "Gain <6>+0.05x Chocolate Production <7>per second and <b>+1 Cold Resistance<7>."),
    HOTSPOT_TONIC("Hotspot Tonic", ItemType.HOTSPOT_TONIC_MIXIN,
            "Grants a <a>+10% <7>chance to catch <d>Hotspot Sea Creatures <7>while fishing in a <d>Hotspot<7>."),
    PIG_BRAIN("Pig Brain", ItemType.PIG_BRAIN_MIXIN,
            "Gain a <a>10% <7>chance to receive an extra item from <6>Shiny Pigs<7>!"),
    GLOWING_MUSH("Glowing Mush", ItemType.MUSHED_MUSHROOM_MIXIN,
            "Gain <b>+30 Fishing Speed <7>if you're not getting it from the <2>Mushed Glowy Tonic<7>."),
    BLIZZARD("Blizzard in a Bottle", ItemType.BLIZZARD_BOTTLE, "Increases the effects of <b>Weather <7>by <a>10%<7>."),
    DEEPTERROR("Deepterror", ItemType.DEEPTERROR_MIXIN,
            "Gain <c>+210 Health <7>and <a>+40 Defense <7>in <d>The End <7>and the <c>Crimson Isle<7>.");

    public static final double FUMES_OVERFLOW_MULTIPLIER = 1.3;
    public static final double CHOCOLATE_PRODUCTION = 0.05;
    public static final double HOTSPOT_CREATURE_CHANCE = 10;
    public static final double SHINY_PIG_EXTRA_ITEM_CHANCE = 0.1;
    public static final double WEATHER_PERCENT = 10;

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
            case HOT_CHOCOLATE -> ItemStatistics.builder().withBase(ItemStatistic.COLD_RESISTANCE, 1D).build();
            case GLOWING_MUSH -> ItemStatistics.builder().withBase(ItemStatistic.FISHING_SPEED, 30D).build();
            case DEEPTERROR -> isDeepterrorIsland() ? ItemStatistics.builder().withBase(ItemStatistic.HEALTH, 210D)
                    .withBase(ItemStatistic.DEFENSE, 40D).build() : ItemStatistics.empty();
            case END_PORTAL_FUMES, HOTSPOT_TONIC, PIG_BRAIN, BLIZZARD -> ItemStatistics.empty();
        };
    }

    private static boolean isDeepterrorIsland() {
        ServerType server = HypixelConst.getTypeLoader().getType();
        return server == ServerType.SKYBLOCK_THE_END || server == ServerType.SKYBLOCK_CRIMSON_ISLE;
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
