package net.swofty.type.skyblockgeneric.entity.mob.mobs.pigyear;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaRandomStrollGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobDefinition;
import net.swofty.type.skyblockgeneric.entity.mob.impl.ProfiledBestiaryMob;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.seasonal.ZodiacYear;
import net.swofty.type.skyblockgeneric.seasonal.pig.ShinyOrb;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Set;

/** Cannot be hurt. It runs away from whoever placed a {@link ShinyOrb} for it until it is chased back to the orb. */
public class MobShinyPig extends ProfiledBestiaryMob {
    private static final MobDefinition DEFINITION = MobDefinition.builder("SHINY_PIG", "Shiny Pig", EntityType.PIG)
            .level(157).stats(100, 0, 100).rewards(235, 52, 172).types(MobType.ANIMAL)
            .loot(new MobLootTable("SHINY_PIG",
                    new MobLootTable.Drop(ItemType.SHINY_SHARD, 1, 100, BestiaryDropRarity.COMMON),
                    new MobLootTable.Drop(ItemType.ENCHANTED_POTATO, 16, 9.6108, BestiaryDropRarity.UNCOMMON),
                    new MobLootTable.Drop(ItemType.ENCHANTED_PORK, 8, 9.6108, BestiaryDropRarity.UNCOMMON),
                    new MobLootTable.Drop(ItemType.FARMING_FOR_DUMMIES, 1, 4.8054, BestiaryDropRarity.RARE),
                    new MobLootTable.Drop(ItemType.ENCHANTED_BAKED_POTATO, 1, 0.4805, BestiaryDropRarity.LEGENDARY),
                    new MobLootTable.Drop(ItemType.ENCHANTED_GRILLED_PORK, 1, 0.4805, BestiaryDropRarity.LEGENDARY),
                    new MobLootTable.Drop(ItemType.BLOOD_GOD_CREST, 1, 0.0961, BestiaryDropRarity.LEGENDARY),
                    new MobLootTable.Drop(ItemType.POTATO_TALISMAN, 1, 0.0481, BestiaryDropRarity.RNGESUS)))
            .gui(new GUIMaterial("621668ef7cb79dd9c22ce3d1f3f4cb6e2559893b6df4a469514e667c16aa4")).bestiary(15, 5).build();
    private static final Set<RegionType> HOMES = Set.of(RegionType.VILLAGE, RegionType.FOREST, RegionType.MOUNTAIN);
    private static final int POPULATION = 4;
    private static final int YEAR_CHECK_TICKS = 100;
    private static final int FLEE_CHECK_TICKS = 5;
    private static final double FLEE_DISTANCE = 6;

    private ShinyOrb orb;

    public MobShinyPig() {
        super(DEFINITION);
    }

    public boolean hasOrb() {
        return orb != null;
    }

    public void follow(ShinyOrb orb) {
        this.orb = orb;
    }

    /** Pays out what a caught pig is worth on its own. */
    public void reward(SkyBlockPlayer player) {
        rewardKill(player);
    }

    @Override
    public List<Populator> getPopulators() {
        return HOMES.stream().map(region -> new Populator(region, POPULATION)).toList();
    }

    @Override
    public boolean canPopulate(Instance instance) {
        return ZodiacYear.PIG.isActive();
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new VanillaRandomStrollGoal(this, 15));
    }

    @Override
    public boolean damage(Damage damage) {
        return false;
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (isRemoved()) return;
        if (orb != null) {
            if (getAliveTicks() % FLEE_CHECK_TICKS == 0) flee(orb.getOwner());
        } else if (getAliveTicks() % YEAR_CHECK_TICKS == 0 && !ZodiacYear.PIG.isActive()) {
            despawnQuietly();
        }
    }

    private void flee(SkyBlockPlayer owner) {
        Vec away = getPosition().sub(owner.getPosition()).asVec().withY(0);
        if (away.isZero() || away.length() > FLEE_DISTANCE) return;
        Pos target = getPosition().add(away.normalize().mul(FLEE_DISTANCE));
        getVanillaNavigator().pathTo(target);
    }
}
