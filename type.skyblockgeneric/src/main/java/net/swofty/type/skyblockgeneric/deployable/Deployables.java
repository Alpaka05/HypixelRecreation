package net.swofty.type.skyblockgeneric.deployable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The deployables standing on this server and who profits from which: one per owner, one buff per player. */
public final class Deployables {
    private static final Map<UUID, DeployedOrb> DEPLOYED = new ConcurrentHashMap<>();
    private static volatile Map<UUID, Deployable> buffs = Map.of();

    private Deployables() {
    }

    public static void deploy(SkyBlockPlayer owner, Deployable deployable) {
        DeployedOrb orb = new DeployedOrb(owner, deployable);
        DeployedOrb previous = DEPLOYED.put(owner.getUuid(), orb);
        if (previous != null) previous.remove();
        orb.setInstance(owner.getInstance(), orb.startPosition());
        owner.getInstance().playSound(Sound.sound(Key.key(deployable.isFlare()
                ? "entity.firework_rocket.launch" : "block.lever.click"), Sound.Source.PLAYER, 1f, 1f), owner.getPosition());
        assignBuffs();
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        Deployable buff = buffs.get(player.getUuid());
        return buff == null ? ItemStatistics.empty() : buff.getStatistics();
    }

    public static double manaRegeneration(SkyBlockPlayer player) {
        Deployable buff = buffs.get(player.getUuid());
        return buff == null ? 0 : buff.getManaRegeneration();
    }

    public static String displayName(SkyBlockPlayer player) {
        Deployable buff = buffs.get(player.getUuid());
        return buff == null ? "" : buff.getDisplayName();
    }

    public static void start(Scheduler scheduler) {
        scheduler.submitTask(() -> {
            second();
            return TaskSchedule.seconds(1);
        }, ExecutionType.TICK_END);
    }

    static void second() {
        if (DEPLOYED.isEmpty()) {
            buffs = Map.of();
            return;
        }
        DEPLOYED.values().removeIf(orb -> {
            if (orb.countDown()) return false;
            orb.remove();
            return true;
        });
        Map<UUID, DeployedOrb> assigned = assignBuffs();
        boolean flaresHeal = HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_CRIMSON_ISLE;
        assigned.forEach((uuid, orb) -> {
            Deployable type = orb.getDeployable();
            if (type.isMining() || type.isFlare() && !flaresHeal) return;
            for (SkyBlockPlayer player : playersIn(orb.getInstance())) {
                if (!player.getUuid().equals(uuid) || player.getHealth() >= player.getMaxHealth()) continue;
                player.heal(player == orb.getOwner() ? type.getHealing() : type.getHealingOthers());
            }
        });
    }

    private static Map<UUID, DeployedOrb> assignBuffs() {
        Map<UUID, DeployedOrb> assigned = new HashMap<>();
        for (DeployedOrb orb : DEPLOYED.values()) {
            for (SkyBlockPlayer player : inRange(orb)) {
                assigned.merge(player.getUuid(), orb, (current, other) ->
                        other.getDeployable().compareTo(current.getDeployable()) > 0 ? other : current);
            }
        }
        Map<UUID, Deployable> best = new HashMap<>();
        assigned.forEach((uuid, orb) -> best.put(uuid, orb.getDeployable()));
        buffs = Map.copyOf(best);
        return assigned;
    }

    /** The owner first, then whoever is closest, up to the limit of the deployable. */
    private static List<SkyBlockPlayer> inRange(DeployedOrb orb) {
        return playersIn(orb.getInstance()).stream()
                .filter(player -> orb.covers(player.getPosition()))
                .sorted(Comparator.comparing((SkyBlockPlayer player) -> player != orb.getOwner())
                        .thenComparingDouble(player -> player.getPosition().distanceSquared(orb.getCentre())))
                .limit(orb.getDeployable().getMaxPlayers())
                .toList();
    }

    private static List<SkyBlockPlayer> playersIn(Instance instance) {
        return instance == null ? List.of() : instance.getPlayers().stream()
                .filter(SkyBlockPlayer.class::isInstance)
                .map(SkyBlockPlayer.class::cast)
                .toList();
    }
}
