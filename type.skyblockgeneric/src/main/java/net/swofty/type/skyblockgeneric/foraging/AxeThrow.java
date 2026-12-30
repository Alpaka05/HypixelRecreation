package net.swofty.type.skyblockgeneric.foraging;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.tag.Tag;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AxeComponent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.skilltree.HotfAbilityService;
import net.swofty.type.skyblockgeneric.skilltree.HotfPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotfService;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeState;
import net.swofty.type.skyblockgeneric.skilltree.ThrownTool;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Right-clicking with an axe on a Foraging Island throws it at a tree, where it sweeps half of the usual logs. */
public final class AxeThrow {
    private static final long COOLDOWN_MS = 1_000;
    private static final double SWEEP_MULTIPLIER = 0.5;
    private static final int HOMING_RADIUS = 5;
    private static final int RICOCHET_RADIUS = 8;
    private static final Tag<Long> READY_AT = Tag.Transient("axe_throw_ready_at");

    private AxeThrow() {
    }

    public static void use(SkyBlockPlayer player, SkyBlockItem axe) {
        if (!axe.hasComponent(AxeComponent.class) || !HotfPerks.onForagingIsland()) return;
        long now = System.currentTimeMillis();
        Long readyAt = player.getTag(READY_AT);
        if (readyAt != null && now < readyAt) return;
        player.setTag(READY_AT, now + cooldown(AccessoryEffects.axeThrowCooldownMultiplier(player)));

        HotfAbilityService.use(player);
        Pos start = player.getPosition().add(0, player.getEyeHeight(), 0);
        Point target = target(player, start);
        if (target == null) return;
        ThrownTool.fly(player, start, target, () -> hit(player, axe, target));
    }

    static long cooldown(double multiplier) {
        return Math.round(COOLDOWN_MS * multiplier);
    }

    static double sweepMultiplier(boolean axeToss) {
        return axeToss ? 1 : SWEEP_MULTIPLIER;
    }

    private static Point target(SkyBlockPlayer player, Pos start) {
        Point target = player.getTargetBlockPosition(ThrownTool.RANGE);
        Instance instance = player.getInstance();
        if (!HotfPerks.onGalatea() || !HotmPerks.has(HotfService.activeTree(player), "homing_axe")
                || target != null && ForagingTreeManager.isTreeLog(instance.getBlock(target))) return target;
        Point aimedAt = target == null ? start.add(start.direction().mul(ThrownTool.RANGE)) : target;
        Point log = ForagingTreeManager.nearestLog(instance, aimedAt, HOMING_RADIUS);
        return log == null ? target : log;
    }

    private static void hit(SkyBlockPlayer player, SkyBlockItem axe, Point log) {
        if (!cut(player, axe, log)) return;
        SkillTreeState tree = HotfService.activeTree(player);
        if (!HotfPerks.ricochets(tree)) return;
        Point next = ForagingTreeManager.nearestOtherTree(player.getInstance(), log, RICOCHET_RADIUS);
        if (next != null) ThrownTool.fly(player, log.asPos(), next, () -> cut(player, axe, next));
    }

    private static boolean cut(SkyBlockPlayer player, SkyBlockItem axe, Point log) {
        Instance instance = player.getInstance();
        if (!ForagingTreeManager.isTreeLog(instance.getBlock(log))) return false;
        SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(log);
        SkyBlockRegenConfiguration mining = region == null ? null : region.getType().getMiningHandler();
        if (mining == null || !mining.getMineableBlocks(instance, log)
                .contains(MineableBlock.materialOf(instance.getBlock(log)))) return false;
        TreeCutting.cut(player, axe, region, log, true);
        return true;
    }
}
