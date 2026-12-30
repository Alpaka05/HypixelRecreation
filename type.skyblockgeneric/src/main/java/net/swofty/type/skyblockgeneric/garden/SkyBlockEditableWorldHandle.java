package net.swofty.type.skyblockgeneric.garden;

import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.block.Block;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Optional;

public interface SkyBlockEditableWorldHandle {
    WorldBuildLimits getBuildLimits();

    default boolean isWithinBounds(Point point) {
        return getBuildLimits().contains(point);
    }

    default boolean canEdit(Point point) {
        return isWithinBounds(point);
    }

    /** @return whether the world handled the block itself, e.g. because it is a plant */
    default boolean breakBlock(SkyBlockPlayer player, SkyBlockItem tool, Point point, Block block) {
        return false;
    }

    default Optional<String> getDeniedBuildMessage(Point point) {
        if (!isWithinBounds(point)) {
            return Optional.of("§cYou can't build any further in this direction!");
        }
        return Optional.of("§cYou can't edit that part yet!");
    }
}
