package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.kyori.adventure.key.Key;
import java.util.List;
import lombok.NonNull;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.region.RegionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Blaze (Stronghold): Lv140, 250,000 health, 210 Combat XP. Counts for the Blaze slayer. Values as of Hypixel's 2026 mob level rework. */
public class MobCrimsonBlaze extends CrimsonBlazeMob {

    public MobCrimsonBlaze() {
        super(EntityType.BLAZE);
    }

    @Override
    public String getDisplayName() {
        return "Blaze";
    }

    @Override
    public Integer getLevel() {
        return 140;
    }

    @Override
    protected RegionType homeRegion() {
        return RegionType.STRONGHOLD;
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, 250000D)
                .withBase(ItemStatistic.DAMAGE, 2000D)
                .withBase(ItemStatistic.SPEED, 100D)
                .build();
    }

    @Override
    public @Nullable SkyBlockLootTable getLootTable() {
        return new SkyBlockLootTable(Key.key("skyblock", "mob/crimson_blaze")) {
            @Override
            public @NonNull List<LootRecord> getLootTable() {
                return List.of(
                        new LootRecord(ItemType.BLAZE_ROD, makeAmountBetween(1, 1), 100, BestiaryDropRarity.COMMON),
                        new LootRecord(ItemType.BLAZE_ASHES, 1, 20, BestiaryDropRarity.UNCOMMON),
                        new LootRecord(ItemType.RAMPART_BOOTS, 1, 2.5, BestiaryDropRarity.RARE),
                        new LootRecord(ItemType.CYCLAMEN_DYE, 1, 0.00002, BestiaryDropRarity.RNGESUS)
                );
            }

            @Override
            public @NotNull CalculationMode getCalculationMode() {
                return CalculationMode.CALCULATE_INDIVIDUAL;
            }
        };
    }

    @Override
    public OtherLoot getOtherLoot() {
        return new OtherLoot(210, 46, 154);
    }

    @Override
    public List<MobType> getMobTypes() {
        return List.of(MobType.INFERNAL);
    }

    @Override
    public String getMobID() {
        return "CRIMSON_BLAZE";
    }

    @Override
    public GUIMaterial getGuiMaterial() {
        return new GUIMaterial(Material.BLAZE_ROD);
    }

    @Override
    public List<Populator> getPopulators() {
        return List.of(new Populator(RegionType.STRONGHOLD, 12));
    }

    /** Out from 5 PM to 9 AM SkyBlock time. */
    @Override
    public boolean canPopulate(Instance instance) {
        int hour = SkyBlockCalendar.getHour();
        return hour >= 17 || hour < 9;
    }
}
