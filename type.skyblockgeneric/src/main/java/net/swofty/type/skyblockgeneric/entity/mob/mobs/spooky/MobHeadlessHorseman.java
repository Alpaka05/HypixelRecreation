package net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky;

import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.impl.ProfiledBestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.impl.SpookyMobDefinitions;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;

import java.util.List;

/** Only comes when it is called with a Horseman's Candle. */
public class MobHeadlessHorseman extends ProfiledBestiaryMob {
    private MobPart rider;

    public MobHeadlessHorseman() {
        super(SpookyMobDefinitions.HEADLESS_HORSEMAN);
    }

    @Override
    public void onSpawn() {
        rider = new MobPart(EntityType.SKELETON, this);
        rider.setHelmet(ItemStacks.head(definition.guiMaterial().texture(), Text.empty(), List.of()).build());
        rider.setChestplate(armor(ItemType.SPOOKY_CHESTPLATE));
        rider.setLeggings(armor(ItemType.SPOOKY_LEGGINGS));
        rider.setBoots(armor(ItemType.SPOOKY_BOOTS));
        rider.setItemInMainHand(ItemStack.of(Material.DIAMOND_HOE));
        addPassenger(rider);
    }

    private static ItemStack armor(ItemType type) {
        return new NonPlayerItemUpdater(new SkyBlockItem(type)).getUpdatedItem().build();
    }

    @Override
    public void kill() {
        super.kill();
        removeRider();
    }

    @Override
    public void remove() {
        removeRider();
        super.remove();
    }

    private void removeRider() {
        if (rider != null) rider.remove();
    }
}
