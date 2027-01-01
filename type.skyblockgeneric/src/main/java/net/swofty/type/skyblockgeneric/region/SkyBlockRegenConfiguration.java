package net.swofty.type.skyblockgeneric.region;

import java.util.Set;
import java.util.Comparator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.SharedInstance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public abstract class SkyBlockRegenConfiguration {
    private static final double CROP_REGROW_RADIUS = 16;
    private static final Set<String> CROPS = Set.of("minecraft:wheat", "minecraft:carrots", "minecraft:potatoes",
            "minecraft:nether_wart", "minecraft:melon", "minecraft:pumpkin", "minecraft:carved_pumpkin", "minecraft:cocoa",
            "minecraft:sugar_cane", "minecraft:cactus", "minecraft:red_mushroom", "minecraft:brown_mushroom");

    private static final long GEMSTONE_REGENERATION_TIME = 180_000;

    private final Map<BlockVec, MiningTask> activeMiningTasks = new ConcurrentHashMap<>();

    public abstract MiningTask handleStageOne(MiningTask task, Pos brokenBlock);

    public abstract MiningTask handleStageTwo(MiningTask task, Pos brokenBlock);

    public abstract List<Material> getMineableBlocks(Instance instance, Point point);

    public abstract long getRegenerationTime();

    public void addToQueue(SkyBlockPlayer player, Pos block, SharedInstance instance) {
        Optional<MiningTask> taskExists = findMiningTask(block);

        if (taskExists.isPresent()) {
            // Stage 2 Handler
            var task = handleStageTwo(new MiningTask(
                    player,
                    block,
                    null,
                    null,
                    instance,
                    System.currentTimeMillis() + getRegenerationTime(),
                    2,
                    getInitialBlockFromPos(block).get(),
                    taskExists.get().getInitialMinedBlock()), block);
            if (task.getIntermediaryBlock() == null || task.getReviveBlock() == null) {
                // There is no stage 2 for this MiningConfiguration
                return;
            }

            instance.setBlock(block, task.getIntermediaryBlock());
            activeMiningTasks.put(block.asBlockVec(), task);
        } else {
            // Stage 1 Handler
            var task = handleStageOne(new MiningTask(
                    player,
                    block,
                    null,
                    null,
                    instance,
                    System.currentTimeMillis() + getRegenerationTime(),
                    1,
                    null,
                    instance.getBlock(block)), block);
            if (task.getIntermediaryBlock() == null || task.getReviveBlock() == null) return;
            task.setInitialReviveBlock(task.getReviveBlock());
            activeMiningTasks.put(block.asBlockVec(), task);
            instance.setBlock(block, task.getIntermediaryBlock());
        }
    }

    /**
     * Gemstone veins break away completely and take three minutes to grow back.
     */
    protected static MiningTask regrowGemstone(MiningTask task) {
        task.setIntermediaryBlock(Block.AIR);
        task.setReviveBlock(task.getInitialMinedBlock());
        task.setRegenerationTime(System.currentTimeMillis() + GEMSTONE_REGENERATION_TIME);
        return task;
    }

    private Optional<MiningTask> findMiningTask(Pos block) {
        return Optional.ofNullable(activeMiningTasks.get(block.asBlockVec()));
    }

    /** Halves the time until a block that was just broken is back. */
    public void regenerateTwiceAsFast(Pos block) {
        long now = System.currentTimeMillis();
        findMiningTask(block).ifPresent(task -> task.setRegenerationTime(now + (task.getRegenerationTime() - now) / 2));
    }

    public Optional<Block> getInitialBlockFromPos(Pos block) {
        return findMiningTask(block).map(MiningTask::getInitialReviveBlock);
    }

    public void removeExistingTask(Pos block) {
        activeMiningTasks.remove(block.asBlockVec());
    }

    /** Brings back the closest harvested crop around a player early. */
    public static void regrowCropNear(SkyBlockPlayer player) {
        Arrays.stream(RegionType.values()).map(RegionType::getMiningHandler).filter(Objects::nonNull).distinct()
                .flatMap(mining -> mining.activeMiningTasks.values().stream())
                .filter(task -> task.getInitialMinedBlock() != null && CROPS.contains(task.getInitialMinedBlock().name()))
                .filter(task -> task.getInstance() == player.getInstance() && task.getRegenerationTime() > System.currentTimeMillis()
                        && task.getPosition().distance(player.getPosition()) <= CROP_REGROW_RADIUS)
                .min(Comparator.comparingDouble(task -> task.getPosition().distance(player.getPosition())))
                .ifPresent(task -> task.setRegenerationTime(System.currentTimeMillis()));
    }

    public static void startRepeater(Scheduler scheduler) {
        scheduler.submitTask(() -> {
            Arrays.stream(RegionType.values())
                    .parallel() // parallelism for time-consuming operations
                    .map(RegionType::getMiningHandler) // map to mining handlers
                    .filter(Objects::nonNull) // filter out null mining handlers
                    .forEach(mining -> ScheduleUtility.runIsolated("block regeneration", () -> {
                        mining.activeMiningTasks.forEach((position, task) -> {
                            if (task.getRegenerationTime() <= System.currentTimeMillis()) {
                                task.getInstance().setBlock(task.getPosition(), task.getReviveBlock());

                                if (task.getStage() == 2) {
                                    task.setStage(1);
                                    task.setRegenerationTime(System.currentTimeMillis() + mining.getRegenerationTime());
                                    task.setIntermediaryBlock(task.getReviveBlock());
                                    task.setReviveBlock(task.getInitialReviveBlock());
                                } else {
                                    mining.activeMiningTasks.remove(position, task);
                                }
                            }
                        });
                    }));
            return TaskSchedule.tick(20);
        });
    }

    public static Block getRandomBlock(RegenerationConfig... regenerationConfigs) {
        int totalChance = Arrays.stream(regenerationConfigs).mapToInt(RegenerationConfig::chance).sum();

        int random = ThreadLocalRandom.current().nextInt(totalChance);
        int currentCumulativeChance = 0;

        for (RegenerationConfig config : regenerationConfigs) {
            currentCumulativeChance += config.chance();
            if (random < currentCumulativeChance) {
                return config.block();
            }
        }
        return null;
    }

    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class MiningTask {
        SkyBlockPlayer playerWhoInitiated;
        Pos position;
        Block intermediaryBlock;
        Block reviveBlock;
        SharedInstance instance;
        long regenerationTime;
        int stage;
        Block initialReviveBlock;
        Block initialMinedBlock;

        public static MiningTask never() {
            return MiningTask.builder().build();
        }
    }

    public record RegenerationConfig(int chance, Block block) { }
}