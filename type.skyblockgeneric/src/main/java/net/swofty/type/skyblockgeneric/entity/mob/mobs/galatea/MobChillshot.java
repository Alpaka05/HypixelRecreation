package net.swofty.type.skyblockgeneric.entity.mob.mobs.galatea;

import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.goal.RangedAttackGoal;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.utils.time.TimeUnit;
import net.swofty.type.skyblockgeneric.entity.mob.ai.RandomRegionStrollGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.ProfiledBestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.impl.StandardMobDefinitions;
import net.swofty.type.skyblockgeneric.region.RegionType;

import java.util.List;

public class MobChillshot extends ProfiledBestiaryMob {
    public MobChillshot() {
        super(StandardMobDefinitions.CHILLSHOT);
        setItemInMainHand(ItemStack.of(Material.BOW));
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(
                new RangedAttackGoal(this, 40, 10, 8, true, 1, 0.1, TimeUnit.SERVER_TICK),
                new RandomRegionStrollGoal(this, 15, RegionType.WYRMGROVE_TOMB));
    }
}
