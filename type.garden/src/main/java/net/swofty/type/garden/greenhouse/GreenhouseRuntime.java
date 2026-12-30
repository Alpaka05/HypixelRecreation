package net.swofty.type.garden.greenhouse;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.GardenServices;
import net.swofty.type.garden.config.GardenPlotDefinition;
import net.swofty.type.garden.farming.GardenCrop;
import net.swofty.type.garden.farming.GardenFarming;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.garden.GardenData.GreenhousePlant;
import net.swofty.type.skyblockgeneric.garden.GardenData.GreenhousePlot;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.SkullHeadComponent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

/** Keeps the Greenhouses of the loaded Gardens growing and shows them in the middle of their plots. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GreenhouseRuntime {
    private static final int GROUND_Y = 70;
    private static final int PLANT_HEIGHT = 3;
    private static final int MAXIMUM_CATCH_UP_CYCLES = 200;
    private static final int RIPE_AGE = 7;
    private static final Map<ItemType, Block> SOILS = Map.of(ItemType.DIRT, Block.FARMLAND, ItemType.SAND, Block.SAND,
            ItemType.SOUL_SAND, Block.SOUL_SAND, ItemType.MYCELIUM, Block.MYCELIUM, ItemType.END_STONE, Block.END_STONE);

    /** A plant slot somebody clicked, broke or aims at. */
    public record Target(GreenhousePlot plot, int slot, Greenhouse greenhouse) {
        public @Nullable GreenhousePlant plant() {
            Integer anchor = greenhouse.anchor(slot);
            return anchor == null ? null : plot.getPlants().get(anchor);
        }
    }

    public static void start(Scheduler scheduler) {
        scheduler.submitTask(() -> {
            SkyBlockGarden.getLoadedGardens().forEach(GreenhouseRuntime::tick);
            return TaskSchedule.seconds(1);
        }, ExecutionType.TICK_END);
    }

    private static void tick(SkyBlockGarden garden) {
        Instance instance = garden.getGardenInstance();
        if (instance == null || instance.getPlayers().isEmpty()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) instance.getPlayers().iterator().next();
        if (player.getSkyblockDataHandler() == null) return;
        GardenData.GardenGreenhouseData data = GardenGuiSupport.greenhouse(player);
        if (data.getGreenhouses().isEmpty()) return;

        boolean grown = grow(data, System.currentTimeMillis(), AccessoryEffects.mutationChanceMultiplier(player));
        if (grown || garden.getShownGreenhouses() != data.getGreenhouses().size()) {
            data.getGreenhouses().forEach(plot -> show(garden, plot));
            garden.setShownGreenhouses(data.getGreenhouses().size());
        }
    }

    /** Also catches up on the cycles nobody was there for. */
    static boolean grow(GardenData.GardenGreenhouseData data, long now, double mutationMultiplier) {
        GardenGreenhouseService service = GardenServices.greenhouse();
        if (data.getNextGrowthCycleAt() <= 0) data.setNextGrowthCycleAt(now + service.getCycleMillis(data));
        int cycles = 0;
        while (data.getNextGrowthCycleAt() <= now && cycles < MAXIMUM_CATCH_UP_CYCLES) {
            long cycleAt = data.getNextGrowthCycleAt();
            for (GreenhousePlot plot : data.getGreenhouses()) {
                new Greenhouse(plot, service.getCrops()).grow(cycleAt, service.getDecayMillis(), mutationMultiplier, ThreadLocalRandom.current());
            }
            data.setNextGrowthCycleAt(cycleAt + service.getCycleMillis(data));
            cycles++;
        }
        if (data.getNextGrowthCycleAt() <= now) data.setNextGrowthCycleAt(now + service.getCycleMillis(data));
        return cycles > 0;
    }

    /** @return why the Greenhouse cannot be built there, null after it has been built */
    public static @Nullable String build(SkyBlockPlayer player, SkyBlockGarden garden, GardenPlotDefinition plot) {
        GardenData.GardenGreenhouseData data = GardenGuiSupport.greenhouse(player);
        if (data.getGreenhouses().size() >= data.getUnlockedGreenhouses()) return "§cYou haven't unlocked another Greenhouse yet!";
        Instance instance = player.getInstance();
        BlockVec origin = origin(plot);
        List<Point> area = new ArrayList<>();
        for (int x = 0; x < Greenhouse.WIDTH; x++) {
            for (int z = 0; z < Greenhouse.WIDTH; z++) {
                for (int y = 0; y <= PLANT_HEIGHT; y++) area.add(origin.add(x, y, z));
            }
        }
        area.forEach(position -> instance.loadOptionalChunk(position).join());
        if (area.stream().anyMatch(position -> position.blockY() > GROUND_Y && !instance.getBlock(position).air())) {
            return "§cClear the middle of this plot before you build a Greenhouse there!";
        }
        GreenhousePlot greenhouse = new GreenhousePlot();
        greenhouse.setPlotId(plot.id());
        greenhouse.setSlots(new LinkedHashSet<>(Greenhouse.startingSlots(GardenServices.greenhouse().getStartingSlots())));
        data.getGreenhouses().add(greenhouse);
        GardenGuiSupport.core(player).getPlotPresets().put(plot.id(), "GREENHOUSE");
        player.removeItemFromPlayer(ItemType.GREENHOUSE_BLUEPRINT, 1);
        return null;
    }

    public static Pos center(GardenPlotDefinition plot) {
        return new Pos((plot.region().minX() + plot.region().maxX() + 1) / 2D, GROUND_Y + 1, (plot.region().minZ() + plot.region().maxZ() + 1) / 2D);
    }

    private static BlockVec origin(GardenPlotDefinition plot) {
        Pos center = center(plot);
        return new BlockVec(center.blockX() - Greenhouse.WIDTH / 2, GROUND_Y, center.blockZ() - Greenhouse.WIDTH / 2);
    }

    public static @Nullable Target at(SkyBlockGarden garden, GardenData.GardenGreenhouseData data, Point position) {
        if (position.blockY() < GROUND_Y || position.blockY() > GROUND_Y + PLANT_HEIGHT) return null;
        for (GreenhousePlot plot : data.getGreenhouses()) {
            GardenPlotDefinition definition = garden.getPlotService().getPlot(plot.getPlotId());
            if (definition == null) continue;
            BlockVec origin = origin(definition);
            int x = position.blockX() - origin.blockX();
            int z = position.blockZ() - origin.blockZ();
            if (x < 0 || z < 0 || x >= Greenhouse.WIDTH || z >= Greenhouse.WIDTH) continue;
            return new Target(plot, Greenhouse.slot(x, z), new Greenhouse(plot, GardenServices.greenhouse().getCrops()));
        }
        return null;
    }

    /** @return whether a plant slot was clicked */
    public static boolean use(SkyBlockPlayer player, SkyBlockGarden garden, Point clicked) {
        Target target = at(garden, GardenGuiSupport.greenhouse(player), clicked);
        if (target == null) return false;
        SkyBlockItem held = new SkyBlockItem(player.getItemInMainHand());
        ItemType type = held.getAttributeHandler().getPotentialType();
        if (WateringCan.of(type) != null) {
            WateringCan.use(player, garden, held);
            return true;
        }
        if (!target.plot().getSlots().contains(target.slot())) {
            unlock(player, target, type);
        } else if (target.plant() != null) {
            describe(player, target);
        } else if (SOILS.containsKey(type)) {
            changeSoil(player, target, type);
        } else {
            plant(player, target, type);
        }
        show(garden, target.plot());
        return true;
    }

    private static void unlock(SkyBlockPlayer player, Target target, @Nullable ItemType held) {
        if (held != ItemType.ETHEREAL_VINE) {
            player.sendMessage("§cYou need an Ethereal Vine to unlock this slot!");
            return;
        }
        if (!Greenhouse.isAdjacent(target.plot().getSlots(), target.slot())) {
            player.sendMessage("§cYou can only unlock slots next to unlocked ones!");
            return;
        }
        target.plot().getSlots().add(target.slot());
        GardenData.GardenGreenhouseData data = GardenGuiSupport.greenhouse(player);
        data.setSpentEtherealVines(data.getSpentEtherealVines() + 1);
        GardenFarming.consumeHeld(player);
        player.playSuccessSound();
    }

    private static void changeSoil(SkyBlockPlayer player, Target target, ItemType soil) {
        String current = target.greenhouse().soil(target.slot());
        String next = soil == ItemType.DIRT ? Greenhouse.DEFAULT_SOIL : soil.name();
        if (current.equals(next)) return;
        target.plot().getSoils().put(target.slot(), next);
        GardenFarming.consumeHeld(player);
        player.addAndUpdateItem(current.equals(Greenhouse.DEFAULT_SOIL) ? ItemType.DIRT : ItemType.valueOf(current));
    }

    private static void plant(SkyBlockPlayer player, Target target, @Nullable ItemType held) {
        GreenhouseCrop crop = cropOf(held);
        if (crop == null) return;
        if (!target.greenhouse().canPlant(crop, target.slot())) {
            player.sendMessage("§cThis plant can't grow here!");
            return;
        }
        target.greenhouse().plant(crop, target.slot(), System.currentTimeMillis());
        if (held != ItemType.FLINT_AND_STEEL) GardenFarming.consumeHeld(player);
    }

    private static @Nullable GreenhouseCrop cropOf(@Nullable ItemType held) {
        if (held == null) return null;
        if (held == ItemType.FLINT_AND_STEEL) return GardenServices.greenhouse().getCrop("FIRE");
        GreenhouseCrop crop = GardenServices.greenhouse().getCrop(held.name());
        if (crop != null && !crop.id().equals("WHEAT") && !crop.id().equals("PUMPKIN") && !crop.id().equals("MELON_SLICE")) return crop;
        GardenCrop seeded = GardenCrop.bySeed(held);
        return seeded == null ? null : GardenServices.greenhouse().getCrop(seeded.getCrop().name());
    }

    private static void describe(SkyBlockPlayer player, Target target) {
        GreenhousePlant plant = target.plant();
        GreenhouseCrop crop = target.greenhouse().crop(plant);
        if (crop == null || crop.isIngredient()) return;
        player.sendMessage("§a" + crop.displayName() + " §7- Growth Stage: §e" + plant.getStage() + "§7/§a" + crop.stages()
                + (crop.needsWater() ? " §7- Water: §b" + Math.round(plant.getWater()) + "%" : ""));
    }

    /** @return whether the block belongs to a Greenhouse */
    public static boolean breakBlock(SkyBlockPlayer player, SkyBlockGarden garden, Point position) {
        Target target = at(garden, GardenGuiSupport.greenhouse(player), position);
        if (target == null) return false;
        GreenhousePlant plant = position.blockY() > GROUND_Y ? target.plant() : null;
        if (plant != null) {
            harvest(player, target, plant, position);
            show(garden, target.plot());
        }
        return true;
    }

    private static void harvest(SkyBlockPlayer player, Target target, GreenhousePlant plant, Point position) {
        GardenGreenhouseService service = GardenServices.greenhouse();
        GardenData.GardenGreenhouseData data = GardenGuiSupport.greenhouse(player);
        Greenhouse greenhouse = target.greenhouse();
        int anchor = greenhouse.anchor(target.slot());
        GreenhouseCrop crop = greenhouse.crop(plant);
        boolean ripe = greenhouse.isRipe(plant);
        double yield = crop == null ? 0 : 1 + service.getUniqueCropBonus(data)
                + GreenhouseEffect.yieldBonus(greenhouse.effects(anchor, crop.size()));
        greenhouse.remove(anchor, System.currentTimeMillis());
        if (crop == null || crop.id().equals("FIRE")) return;

        ItemType item = ItemType.get(crop.id());
        if (crop.isIngredient() || crop.mutation() && plant.isPlaced()) {
            player.addAndUpdateItem(item);
            return;
        }
        if (!ripe) {
            if (!crop.mutation()) player.addAndUpdateItem(seedOf(crop));
            return;
        }

        List<SkyBlockItem> drops = new ArrayList<>();
        crop.drops().forEach((drop, amount) -> drops.add(new SkyBlockItem(ItemType.valueOf(drop), (int) Math.round(amount * yield))));
        Material material = drops.isEmpty() ? item.material : drops.getFirst().getAttributeHandler().getPotentialType().material;
        if (crop.mutation()) {
            data.getMutationHarvests().merge(crop.id(), 1, Integer::sum);
            player.addAndUpdateItem(item);
            if (ThreadLocalRandom.current().nextDouble() < service.getVineChance(crop.rarity())) {
                player.addAndUpdateItem(ItemType.ETHEREAL_VINE);
            }
        }
        if (!drops.isEmpty()) GardenFarming.award(player, material, drops, position, false);
    }

    private static ItemType seedOf(GreenhouseCrop crop) {
        return Arrays.stream(GardenCrop.values()).filter(candidate -> candidate.name().equals(crop.id())
                        || candidate.getCrop().name().equals(crop.id())).findFirst().map(GardenCrop::getSeed)
                .orElseGet(() -> ItemType.valueOf(crop.id()));
    }

    static void show(SkyBlockGarden garden, GreenhousePlot plot) {
        Instance instance = garden.getGardenInstance();
        GardenPlotDefinition definition = garden.getPlotService().getPlot(plot.getPlotId());
        if (instance == null || definition == null) return;
        BlockVec origin = origin(definition);
        Greenhouse greenhouse = new Greenhouse(plot, GardenServices.greenhouse().getCrops());
        int edge = Greenhouse.WIDTH - 1;
        CompletableFuture.allOf(instance.loadOptionalChunk(origin), instance.loadOptionalChunk(origin.add(edge, 0, 0)),
                        instance.loadOptionalChunk(origin.add(0, 0, edge)), instance.loadOptionalChunk(origin.add(edge, 0, edge)))
                .thenRun(() -> blocks(plot, greenhouse).forEach((offset, block) -> {
                    Point position = origin.add(offset);
                    if (instance.isChunkLoaded(position) && !instance.getBlock(position).equals(block)) instance.setBlock(position, block);
                }));
    }

    private static Map<BlockVec, Block> blocks(GreenhousePlot plot, Greenhouse greenhouse) {
        Map<BlockVec, Block> blocks = new LinkedHashMap<>();
        for (int slot = 0; slot < Greenhouse.WIDTH * Greenhouse.WIDTH; slot++) {
            int x = slot % Greenhouse.WIDTH;
            int z = slot / Greenhouse.WIDTH;
            Block soil = plot.getSlots().contains(slot) ? Block.fromKey("minecraft:" + greenhouse.soil(slot).toLowerCase()) : Block.GREEN_TERRACOTTA;
            blocks.put(new BlockVec(x, 0, z), soil.compare(Block.FARMLAND) ? soil.withProperty("moisture", "7") : soil);
            Integer anchor = greenhouse.anchor(slot);
            List<Block> plant = anchor == null ? List.of() : column(greenhouse, plot.getPlants().get(anchor));
            for (int y = 0; y < PLANT_HEIGHT; y++) blocks.put(new BlockVec(x, y + 1, z), y < plant.size() ? plant.get(y) : Block.AIR);
        }
        return blocks;
    }

    private static List<Block> column(Greenhouse greenhouse, GreenhousePlant plant) {
        GreenhouseCrop crop = greenhouse.crop(plant);
        if (crop == null) return List.of();
        double progress = crop.stages() == 0 ? 1 : (double) plant.getStage() / crop.stages();
        boolean ripe = progress >= 1;
        return switch (crop.id()) {
            case "WHEAT" -> List.of(aged(Block.WHEAT, RIPE_AGE, progress));
            case "CARROT" -> List.of(aged(Block.CARROTS, RIPE_AGE, progress));
            case "POTATO" -> List.of(aged(Block.POTATOES, RIPE_AGE, progress));
            case "PUMPKIN" -> List.of(ripe ? Block.PUMPKIN : aged(Block.PUMPKIN_STEM, RIPE_AGE, progress));
            case "MELON_SLICE" -> List.of(ripe ? Block.MELON : aged(Block.MELON_STEM, RIPE_AGE, progress));
            case "NETHER_WART" -> List.of(aged(Block.NETHER_WART, 3, progress));
            case "COCOA_BEANS" -> List.of(aged(Block.COCOA, 2, progress));
            case "SUGAR_CANE", "CACTUS" -> {
                Block block = crop.id().equals("CACTUS") ? Block.CACTUS : Block.SUGAR_CANE;
                yield java.util.Collections.nCopies(1 + (int) (progress * (PLANT_HEIGHT - 1)), block);
            }
            case "RED_MUSHROOM" -> List.of(Block.RED_MUSHROOM);
            case "BROWN_MUSHROOM" -> List.of(Block.BROWN_MUSHROOM);
            case "SUNFLOWER" -> flower(Block.SUNFLOWER, ripe);
            case "WILD_ROSE" -> flower(Block.ROSE_BUSH, ripe);
            case "MOONFLOWER" -> List.of(ripe ? Block.BLUE_ORCHID : Block.TORCHFLOWER_CROP);
            case "FIRE" -> List.of(Block.FIRE);
            case Greenhouse.DEAD_PLANT -> List.of(Block.DEAD_BUSH);
            default -> List.of(head(crop.id()));
        };
    }

    private static Block aged(Block block, int maximumAge, double progress) {
        return block.withProperty("age", String.valueOf((int) (maximumAge * progress)));
    }

    private static List<Block> flower(Block block, boolean ripe) {
        Block lower = block.withProperty("half", "lower");
        return ripe ? List.of(lower, block.withProperty("half", "upper")) : List.of(lower);
    }

    private static Block head(String id) {
        SkyBlockItem item = new SkyBlockItem(ItemType.valueOf(id));
        String texture = item.getComponent(SkullHeadComponent.class).getSkullTexture(item);
        String value = Base64.getEncoder().encodeToString(("{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/"
                + texture + "\"}}}").getBytes(StandardCharsets.UTF_8));
        CompoundBinaryTag property = CompoundBinaryTag.builder().putString("name", "textures").putString("value", value).build();
        return Block.PLAYER_HEAD.withNbt(CompoundBinaryTag.builder().put("profile", CompoundBinaryTag.builder()
                .put("properties", ListBinaryTag.from(List.of(property))).build()).build());
    }

    /** The slots a watering can reaches around the one it aims at. */
    static Set<Integer> slotsWithin(int slot, int radius) {
        int x = slot % Greenhouse.WIDTH;
        int z = slot / Greenhouse.WIDTH;
        Set<Integer> slots = new LinkedHashSet<>();
        for (int nx = Math.max(0, x - radius); nx <= Math.min(Greenhouse.WIDTH - 1, x + radius); nx++) {
            for (int nz = Math.max(0, z - radius); nz <= Math.min(Greenhouse.WIDTH - 1, z + radius); nz++) slots.add(Greenhouse.slot(nx, nz));
        }
        return slots;
    }
}
