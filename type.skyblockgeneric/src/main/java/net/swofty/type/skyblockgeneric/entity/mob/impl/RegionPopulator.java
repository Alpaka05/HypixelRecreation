package net.swofty.type.skyblockgeneric.entity.mob.impl;

import lombok.Builder;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.entity.mob.MobRegistry;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface RegionPopulator {
    List<Populator> getPopulators();

    default boolean canPopulate(Instance instance) {
        return true;
    }

    static void populateRegion(MobRegistry registry, Populator populator) {
        if (HypixelConst.getInstanceContainer() == null) return;
        Pos randomPosition = findSpawnPosition(populator.regionType(), HypixelConst.getInstanceContainer());

        if (randomPosition == null) return;

        if (!HypixelConst.getInstanceContainer().isChunkLoaded(randomPosition))
            HypixelConst.getInstanceContainer().loadChunk(randomPosition).join();

        SkyBlockMob mob = registry.asMob();
        mob.setInstance(HypixelConst.getInstanceContainer(), randomPosition);
    }

    /**
     * Regions overlap and a mob belongs to the smallest one around it. A spot inside a smaller region of
     * another type is refused: the mob would never count towards this population and be spawned again forever.
     */
    static @Nullable Pos findSpawnPosition(RegionType type, Instance instance) {
        for (int attempt = 0; attempt < 4; attempt++) {
            SkyBlockRegion region = SkyBlockRegion.getRandomRegionOfType(type);
            if (region == null) return null;

            Pos position = region.getRandomPositionForEntity(instance);
            if (position == null) continue;

            SkyBlockRegion owner = SkyBlockRegion.getRegionOfPosition(position);
            if (owner != null && owner.getType() == type) return position;
        }
        return null;
    }

    @Builder
    record Populator(RegionType regionType, int minimumAmountToPopulate) {}
}
