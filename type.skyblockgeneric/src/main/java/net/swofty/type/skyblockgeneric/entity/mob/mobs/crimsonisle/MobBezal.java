package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.kyori.adventure.key.Key;
import java.util.List;
import lombok.NonNull;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Bezal (Stronghold): Lv144, 300,000 health, 216 Combat XP. Counts for the Blaze slayer. Values as of Hypixel's 2026 mob level rework. */
public class MobBezal extends CrimsonBlazeMob {
    private static final float DEATH_DAMAGE = 1_000;
    private static final int DEATH_FIRE_TICKS = 100;

    public MobBezal() {
        super(EntityType.BLAZE);
    }

    @Override
    public String getDisplayName() {
        return "Bezal";
    }

    @Override
    public Integer getLevel() {
        return 144;
    }

    @Override
    protected RegionType homeRegion() {
        return RegionType.STRONGHOLD;
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, 300000D)
                .withBase(ItemStatistic.DAMAGE, 2000D)
                .withBase(ItemStatistic.SPEED, 100D)
                .build();
    }

    @Override
    public @Nullable SkyBlockLootTable getLootTable() {
        return new SkyBlockLootTable(Key.key("skyblock", "mob/bezal")) {
            @Override
            public @NonNull List<LootRecord> getLootTable() {
                return List.of(
                        new LootRecord(ItemType.BLAZE_ROD, makeAmountBetween(4, 4), 100, BestiaryDropRarity.COMMON),
                        new LootRecord(ItemType.BEZOS, 1, 10, BestiaryDropRarity.UNCOMMON),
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
        return new OtherLoot(216, 48, 158);
    }

    @Override
    public List<MobType> getMobTypes() {
        return List.of(MobType.INFERNAL);
    }

    @Override
    public String getMobID() {
        return "BEZAL";
    }

    @Override
    public GUIMaterial getGuiMaterial() {
        return new GUIMaterial(Material.BLAZE_POWDER);
    }

    @Override
    public List<Populator> getPopulators() {
        return List.of(new Populator(RegionType.STRONGHOLD, 4));
    }

    @Override
    public void kill() {
        super.kill();
        if (getLastDamageSource() == null
                || !(getLastDamageSource().getAttacker() instanceof SkyBlockPlayer player)) return;

        player.damage(new EntityDamage(this, DEATH_DAMAGE));
        player.setFireTicks(DEATH_FIRE_TICKS);
        player.sendMessage("<7>The nearby blaze died and set you on fire for <c>1000 <7>damage!");
    }
}
