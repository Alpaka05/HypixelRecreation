package net.swofty.type.skyblockgeneric.entity.mob;

import net.minestom.server.entity.EntityType;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;

public abstract class BestiaryMob extends SkyBlockMob {
    public BestiaryMob(EntityType entityType) {
        super(entityType);
    }

    protected BestiaryMob(EntityType entityType, boolean initialize) {
        super(entityType, initialize);
    }

    public abstract String getMobID();

    public GUIMaterial getGuiMaterial() {
        BestiaryFamily family = BestiaryRegistry.family(getMobID());
        return family == null ? new GUIMaterial(Material.PLAYER_HEAD) : family.icon();
    }
}
