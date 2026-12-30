package net.swofty.type.garden.farming;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.item.Material;
import net.minestom.server.tag.Tag;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.garden.GardenServices;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.mining.MiningFormulas;
import net.swofty.type.skyblockgeneric.region.mining.RegionMining;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GardenFarming {
    private static final Tag<Boolean> PLAYER_PLACED = Tag.Boolean("player_placed");
    private static final List<Block> TILLABLE = List.of(Block.DIRT, Block.GRASS_BLOCK);
    private static final int COCOA_PER_POD = 3;
    private static final double FLOWER_FARMING_XP = 4;

    /** @return whether the click was about farming, so nothing else may happen with it */
    public static boolean use(SkyBlockPlayer player, SkyBlockGarden garden, Point clicked, Block block, BlockFace face) {
        SkyBlockItem held = new SkyBlockItem(player.getItemInMainHand());
        ItemType type = held.getAttributeHandler().getPotentialType();
        if (type == null) return false;
        Instance instance = player.getInstance();

        if (type.material.name().endsWith("_hoe")) {
            if (TILLABLE.stream().noneMatch(block::compare) || !instance.getBlock(clicked.add(0, 1, 0)).air()) return false;
            if (mayEdit(player, garden, clicked)) instance.setBlock(clicked, Block.FARMLAND);
            return true;
        }
        if (type == ItemType.WATER_BUCKET) {
            Point target = clicked.relative(face);
            if (!instance.getBlock(target).air()) return false;
            if (!mayEdit(player, garden, target)) return true;
            instance.setBlock(target, Block.WATER);
            consumeHeld(player);
            player.addAndUpdateItem(ItemType.BUCKET);
            return true;
        }
        GardenCrop crop = GardenCrop.bySeed(type);
        return crop != null && plant(player, garden, crop, clicked, block, face);
    }

    private static boolean plant(SkyBlockPlayer player, SkyBlockGarden garden, GardenCrop crop, Point clicked, Block block, BlockFace face) {
        boolean cocoa = crop == GardenCrop.COCOA_BEANS;
        boolean stacks = crop.getKind() == GardenCrop.Kind.COLUMN && block.compare(crop.getBlock());
        boolean side = face != BlockFace.TOP && face != BlockFace.BOTTOM;
        if (!stacks && !crop.growsOn(block) || side != cocoa || face == BlockFace.BOTTOM) return false;
        Point target = clicked.relative(face);
        Instance instance = player.getInstance();
        if (!instance.getBlock(target).air()) return false;
        if (!mayEdit(player, garden, target)) return true;

        int requiredLevel = GardenServices.levels().getCropUnlockLevel(crop.getCrop().name());
        if (GardenGuiSupport.core(player).getLevel() < requiredLevel) {
            player.sendMessage("§cYou need Garden Level " + StringUtility.getAsRomanNumeral(requiredLevel) + " to plant this crop!");
            return true;
        }
        Block planted = crop.getBlock();
        if (cocoa) planted = planted.withProperty("facing", face.getOppositeFace().name().toLowerCase());
        if (planted.getProperty("half") != null) planted = planted.withProperty("half", "lower");
        boolean harvestableAtOnce = crop.getKind() == GardenCrop.Kind.COLUMN || crop.getKind() == GardenCrop.Kind.SPREADING;
        instance.setBlock(target, harvestableAtOnce ? planted.withTag(PLAYER_PLACED, true) : planted);
        consumeHeld(player);
        return true;
    }

    public static boolean mayEdit(SkyBlockPlayer player, SkyBlockGarden garden, Point position) {
        if (garden.canEdit(position)) return true;
        garden.getDeniedBuildMessage(position).ifPresent(player::sendMessage);
        return false;
    }

    public static void consumeHeld(SkyBlockPlayer player) {
        player.setItemInMainHand(player.getItemInMainHand().consume(1));
    }

    /** @return whether the block was a crop. The block a crop stands on takes the crop with it. */
    public static boolean harvest(SkyBlockPlayer player, SkyBlockItem tool, Point position, Block block) {
        Instance instance = player.getInstance();
        GardenCrop crop = GardenCrop.byBlock(block);
        if (crop == null) {
            Point above = position.add(0, 1, 0);
            Block resting = instance.getBlock(above);
            GardenCrop restingCrop = GardenCrop.byBlock(resting);
            if (restingCrop != null && restingCrop != GardenCrop.COCOA_BEANS) harvest(player, tool, above, resting);
            return false;
        }
        switch (crop.getKind()) {
            case AGED -> {
                instance.setBlock(position, Block.AIR);
                if (!crop.isRipe(block)) player.addAndUpdateItem(crop.getSeed());
                else if (crop == GardenCrop.COCOA_BEANS) {
                    award(player, Material.COCOA_BEANS, List.of(new SkyBlockItem(ItemType.COCOA_BEANS, COCOA_PER_POD)), position, false);
                } else awardBlock(player, tool, position, block);
            }
            case STEM -> {
                instance.setBlock(position, Block.AIR);
                player.addAndUpdateItem(crop.getSeed());
            }
            case SPREADING -> {
                instance.setBlock(position, Block.AIR);
                awardBlock(player, tool, position, block);
            }
            case COLUMN -> {
                Point top = position;
                while (instance.getBlock(top.add(0, 1, 0)).compare(crop.getBlock())) top = top.add(0, 1, 0);
                for (Point part = top; part.blockY() >= position.blockY(); part = part.sub(0, 1, 0)) {
                    Block broken = instance.getBlock(part);
                    instance.setBlock(part, Block.AIR);
                    awardBlock(player, tool, part, broken);
                }
            }
            case FLOWER -> harvestFlower(player, instance, position, block, crop);
        }
        return true;
    }

    private static void harvestFlower(SkyBlockPlayer player, Instance instance, Point position, Block block, GardenCrop crop) {
        Point lower = GardenGrowth.isLowerHalf(block) ? position : position.sub(0, 1, 0);
        Point upper = lower.add(0, 1, 0);
        boolean grown = instance.getBlock(upper).compare(crop.getBlock());
        if (grown) instance.setBlock(upper, Block.AIR);
        instance.setBlock(lower, Block.AIR);
        if (!grown) {
            player.addAndUpdateItem(crop.getSeed());
            return;
        }
        ItemType flower = crop == GardenCrop.SUNFLOWER && isNight() ? ItemType.MOONFLOWER : crop.getSeed();
        award(player, flower.material, List.of(new SkyBlockItem(flower)), lower, false);
        player.getSkills().increase(player, SkillCategories.FARMING, FLOWER_FARMING_XP);
    }

    private static boolean isNight() {
        int hour = SkyBlockCalendar.getHour();
        return hour < 6 || hour >= 20;
    }

    private static void awardBlock(SkyBlockPlayer player, SkyBlockItem tool, Point position, Block block) {
        RegionMining.awardDrops(player, tool, player.getStatistics().allStatistics(), player.getRegion(), block, position);
    }

    /** For everything that is not a block with drops of its own. Every drop profits from the fortune of its crop. */
    public static void award(SkyBlockPlayer player, Material material, List<SkyBlockItem> drops, Point position, boolean playerPlaced) {
        ItemStatistics statistics = player.getStatistics().allStatistics();
        for (SkyBlockItem drop : drops) {
            FarmingCrop crop = FarmingCrop.of(drop.getAttributeHandler().getPotentialType());
            if (crop == null) continue;
            double fortune = statistics.getOverall(ItemStatistic.FARMING_FORTUNE) + statistics.getOverall(crop.getFortune());
            drop.setAmount(drop.getAmount() * (1 + MiningFormulas.rollPercentage(fortune, ThreadLocalRandom.current().nextDouble())));
        }
        HypixelEventHandler.callCustomEvent(new CustomBlockBreakEvent(player, material, position, drops, playerPlaced));
        for (SkyBlockItem drop : drops) player.giveLoot(drop, drop.getAmount(), position.asPos());
    }
}
