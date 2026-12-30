package net.swofty.type.garden.greenhouse;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.sound.SoundEvent;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.farming.GardenFarming;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.skyblockgeneric.garden.GardenData.GreenhousePlant;
import net.swofty.type.skyblockgeneric.garden.WateringCanTank;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/** The numbers are per second, a click pays out what the time since the last one is worth. */
@RequiredArgsConstructor
public enum WateringCan {
    HYDRO_CAN_1000(150, 0),
    HYDRO_CAN_TURBO_2000(200, 0),
    HYDRO_CAN_ULTRA_3000(250, 1),
    AQUAMASTER_X(300, 1),
    AQUAMASTER_HYDROMAX(350, 2);

    private static final Tag<Long> LAST_USE = Tag.Transient("watering_can_used_at");
    private static final long LONGEST_CLICK_MS = 250;
    private static final double RANGE = 5;
    private static final double STEP = 0.2;

    private final int waterPerSecond;
    private final int radius;

    static @Nullable WateringCan of(@Nullable ItemType item) {
        return item == null ? null : Arrays.stream(values()).filter(can -> can.name().equals(item.name())).findFirst().orElse(null);
    }

    /** @return whether the item is a watering can or a bucket that was filled */
    public static boolean use(SkyBlockPlayer player, SkyBlockGarden garden, SkyBlockItem held) {
        ItemType type = held.getAttributeHandler().getPotentialType();
        WateringCan can = of(type);
        if (can == null && type != ItemType.BUCKET) return false;

        Instance instance = player.getInstance();
        Pos eyes = player.getPosition().add(0, player.getEyeHeight(), 0);
        Vec direction = eyes.direction().mul(STEP);
        for (int step = 0; step <= RANGE / STEP; step++) {
            Point position = eyes.add(direction.mul(step));
            Block block = instance.getBlock(position);
            if (block.compare(Block.WATER)) {
                if (can == null) fillBucket(player, garden, position);
                else fill(player, held);
                return true;
            }
            GreenhouseRuntime.Target target = can == null ? null : GreenhouseRuntime.at(garden, GardenGuiSupport.greenhouse(player), position);
            if (target != null && target.plant() != null) {
                can.water(player, held, target);
                return true;
            }
            if (block.solid()) return can != null;
        }
        return can != null;
    }

    private static void fillBucket(SkyBlockPlayer player, SkyBlockGarden garden, Point water) {
        if (garden.canEdit(water)) player.getInstance().setBlock(water, Block.AIR);
        GardenFarming.consumeHeld(player);
        player.addAndUpdateItem(ItemType.WATER_BUCKET);
    }

    private static void fill(SkyBlockPlayer player, SkyBlockItem can) {
        WateringCanTank.setWater(can, WateringCanTank.capacity(can));
        player.setItemInHand(can);
        player.playSound(Sound.sound(SoundEvent.ITEM_BUCKET_FILL, Sound.Source.PLAYER, 1, 1));
    }

    private void water(SkyBlockPlayer player, SkyBlockItem can, GreenhouseRuntime.Target target) {
        long now = System.currentTimeMillis();
        Long last = player.getTag(LAST_USE);
        player.setTag(LAST_USE, now);
        double dispensed = waterPerSecond * (last == null ? LONGEST_CLICK_MS : Math.min(LONGEST_CLICK_MS, now - last)) / 1_000D;
        int tank = WateringCanTank.water(can);
        if (tank <= 0) {
            player.sendMessage("§cYour watering can is empty!");
            return;
        }
        double used = 0;
        for (int slot : GreenhouseRuntime.slotsWithin(target.slot(), radius)) {
            Integer anchor = target.greenhouse().anchor(slot);
            if (anchor == null) continue;
            GreenhousePlant plant = target.plot().getPlants().get(anchor);
            GreenhouseCrop crop = target.greenhouse().crop(plant);
            if (crop == null || !crop.needsWater() || target.greenhouse().isRipe(plant)) continue;
            double added = Math.min(Math.min(dispensed, Greenhouse.MAXIMUM_WATER - plant.getWater()), tank - used);
            plant.setWater(plant.getWater() + added);
            used += added;
        }
        if (used <= 0) return;
        WateringCanTank.setWater(can, tank - (int) Math.ceil(used));
        player.setItemInHand(can);
        player.playSound(Sound.sound(SoundEvent.ITEM_BUCKET_EMPTY, Sound.Source.PLAYER, 0.5f, 1.5f));
    }
}
