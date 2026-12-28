package net.swofty.type.skyblockgeneric.skilltree;

import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTM;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.upgrade.PowerScrolls;
import net.swofty.type.skyblockgeneric.item.components.DrillComponent;
import net.swofty.type.skyblockgeneric.item.components.PickaxeComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class HotmAbilityService {
    public static final String MINING_SPEED_BOOST = "mining_speed_boost";
    public static final String PICKOBULUS = "pickobulus";
    public static final String TUNNEL_VISION = "anomalous_desire";
    public static final String MANIAC_MINER = "maniac_miner";
    public static final String GEMSTONE_INFUSION = "gemstone_infusion";
    public static final String SHEER_FORCE = "sheer_force";

    private static final int MANIAC_MINER_FORTUNE_CAP = 500;
    private static final int MANIAC_MINER_MANA = 20;
    private static final Map<UUID, ActiveAbility> ACTIVE = new ConcurrentHashMap<>();

    private HotmAbilityService() {
    }

    public static boolean isPickaxe(SkyBlockItem item) {
        return item.hasComponent(PickaxeComponent.class) || item.hasComponent(DrillComponent.class);
    }

    public static @Nullable TreeNodeDefinition selectedAbility(SkyBlockPlayer player) {
        SkillTreeState tree = HotmService.activeTree(player);
        String selected = tree.getSelectedAbility();
        return selected == null || tree.level(selected) <= 0 ? null : HotmService.node(selected);
    }

    public static void use(SkyBlockPlayer player, SkyBlockItem tool) {
        if (!isPickaxe(tool) || !HotmPerks.onMiningIsland()) return;
        TreeNodeDefinition ability = selectedAbility(player);
        if (ability == null) return;

        DatapointHOTM.PlayerHOTMData data = HotmService.data(player);
        long now = System.currentTimeMillis();
        long remaining = data.getAbilityReadyAt() - now;
        if (remaining > 0) {
            player.sendMessage("<c>Your pickaxe ability is on cooldown for {}s.", (remaining + 999) / 1000);
            return;
        }

        int level = HotmPerks.abilityLevel(HotmService.activeTree(player));
        if (ability.id().equals(PICKOBULUS)) {
            if (!Pickobulus.launch(player, tool)) return;
        } else {
            activate(player, ability, level);
        }

        long cooldown = cooldownSeconds(ability.id(), level) * 1000L;
        if (HotmPerks.hasSkyMallBuff(player, SkyMallBuff.ABILITY_COOLDOWN)) cooldown = cooldown * 80 / 100;
        data.setAbilityReadyAt(now + cooldown);
        HotmService.save(player, data);
        PowerScrolls.trigger(player, tool);

        player.sendMessage("<a>You used your <6>{} <a>Pickaxe Ability!", ability.name());
        player.scheduler().buildTask(() -> player.sendMessage("<6>{} <a>is now available!", ability.name()))
                .delay(TaskSchedule.millis(cooldown)).schedule();
    }

    private static void activate(SkyBlockPlayer player, TreeNodeDefinition ability, int level) {
        int seconds = durationSeconds(ability.id(), level);
        ActiveAbility active = new ActiveAbility(ability.id(), level, System.currentTimeMillis() + seconds * 1000L,
                new AtomicInteger());
        ACTIVE.values().removeIf(ActiveAbility::expired);
        ACTIVE.put(player.getUuid(), active);
        player.scheduler().buildTask(() -> {
            ACTIVE.remove(player.getUuid(), active);
            if (ability.id().equals(MINING_SPEED_BOOST)) {
                player.sendMessage("<c>Your {} has expired!", ability.name());
            }
        }).delay(TaskSchedule.seconds(seconds)).schedule();
    }

    static int durationSeconds(String ability, int level) {
        return switch (ability) {
            case MINING_SPEED_BOOST -> 5 + 5 * level;
            case TUNNEL_VISION -> 30;
            case MANIAC_MINER -> 20 + 5 * level;
            case GEMSTONE_INFUSION, SHEER_FORCE -> 15 + 5 * level;
            default -> 0;
        };
    }

    static int cooldownSeconds(String ability, int level) {
        return switch (ability) {
            case PICKOBULUS -> 70 - 10 * level;
            case TUNNEL_VISION -> level >= 2 ? 110 : 120;
            default -> 120;
        };
    }

    public static boolean isActive(SkyBlockPlayer player, String ability) {
        ActiveAbility active = active(player);
        return active != null && active.id().equals(ability);
    }

    private static @Nullable ActiveAbility active(SkyBlockPlayer player) {
        ActiveAbility active = ACTIVE.get(player.getUuid());
        return active == null || active.expired() ? null : active;
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        ActiveAbility active = active(player);
        return active == null ? ItemStatistics.empty() : statistics(active.id(), active.level(), active.fortune().get());
    }

    static ItemStatistics statistics(String ability, int level, int maniacMinerFortune) {
        return switch (ability) {
            case MINING_SPEED_BOOST -> ItemStatistics.builder()
                    .withAdditivePercentage(ItemStatistic.MINING_SPEED, 150D + 50 * level).build();
            case MANIAC_MINER -> ItemStatistics.builder()
                    .withBase(ItemStatistic.MINING_FORTUNE, (double) maniacMinerFortune).build();
            case SHEER_FORCE -> ItemStatistics.builder().withBase(ItemStatistic.MINING_SPREAD, 200D).build();
            default -> ItemStatistics.empty();
        };
    }

    public static int breakingPower(SkyBlockPlayer player, SkyBlockItem tool) {
        int breakingPower = tool.getAttributeHandler().getBreakingPower();
        return isPickaxe(tool) && isActive(player, MANIAC_MINER) ? breakingPower + 1 : breakingPower;
    }

    public static void onBlockMined(SkyBlockPlayer player) {
        ActiveAbility active = active(player);
        if (active == null || !active.id().equals(MANIAC_MINER) || player.getMana() < MANIAC_MINER_MANA) return;
        player.setMana(player.getMana() - MANIAC_MINER_MANA);
        active.fortune().updateAndGet(fortune -> Math.min(MANIAC_MINER_FORTUNE_CAP, fortune + 5 * active.level()));
    }

    private record ActiveAbility(String id, int level, long expiresAt, AtomicInteger fortune) {
        private boolean expired() {
            return System.currentTimeMillis() >= expiresAt;
        }
    }
}
