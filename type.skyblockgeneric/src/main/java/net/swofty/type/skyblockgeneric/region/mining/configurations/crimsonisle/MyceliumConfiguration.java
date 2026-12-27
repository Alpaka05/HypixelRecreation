package net.swofty.type.skyblockgeneric.region.mining.configurations.crimsonisle;

import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;

import java.util.List;

public class MyceliumConfiguration extends CrimsonIsleConfiguration {

    @Override
    public List<Material> getMineableBlocks(Instance instance, Point point) {
        return List.of(Material.MYCELIUM, Material.NETHER_WART);
    }
}
