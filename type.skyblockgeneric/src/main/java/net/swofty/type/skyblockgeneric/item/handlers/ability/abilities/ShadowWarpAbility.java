package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.slayer.enderman.GravityStorm;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The first cast opens a distortion that pulls enemies in, a second one within five seconds detonates it. */
public class ShadowWarpAbility extends RegisteredAbility {
    private static final int DISTANCE = 10;
    private static final long OPEN_MS = 5000;
    private static final Tag<Warp> OPEN_WARP = Tag.Transient("shadow_warp");

    private record Warp(Instance instance, Pos centre, long closesAt) {
    }

    public ShadowWarpAbility() {
        super("SHADOW_WARP", "Shadow Warp",
                (_, _) -> "<7>Creates a spatial distortion <e>10 <7>blocks ahead of you that sucks all enemies around it. Use this ability again within <e>5 <7>seconds to detonate the warp and deal <c>10,000 <7>damage to enemies near it.",
                AbilityActivation.RIGHT_CLICK, ImplosionAbility.COOLDOWN_TICKS, new AbilityManaCost(ImplosionAbility.MANA_COST),
                (player, _, _, _) -> {
                    open(player);
                    return true;
                });
    }

    @Override
    public boolean recast(SkyBlockPlayer player) {
        Warp warp = player.getTag(OPEN_WARP);
        if (warp == null || System.currentTimeMillis() >= warp.closesAt() || warp.instance() != player.getInstance()) return false;
        player.removeTag(OPEN_WARP);
        ImplosionAbility.explode(player, warp.centre(), "Shadow Warp");
        return true;
    }

    private static void open(SkyBlockPlayer player) {
        Warp warp = new Warp(player.getInstance(), TeleportPath.crosshair(player, DISTANCE), System.currentTimeMillis() + OPEN_MS);
        player.setTag(OPEN_WARP, warp);
        warp.instance().playSound(Sound.sound(Key.key("entity.enderman.teleport"), Sound.Source.PLAYER, 1f, 0.5f), warp.centre());
        player.scheduler().submitTask(() -> {
            if (player.getTag(OPEN_WARP) != warp || System.currentTimeMillis() >= warp.closesAt()) return TaskSchedule.stop();
            warp.instance().sendGroupedPacket(new ParticlePacket(Particle.PORTAL, warp.centre(), new Vec(1, 1, 1), 0.2f, 10));
            AbilityDamage.mobsWithin(warp.instance(), warp.centre(), ImplosionAbility.RADIUS).stream()
                    .filter(mob -> !(mob instanceof SlayerBossMob))
                    .forEach(mob -> GravityStorm.pull(mob, warp.centre()));
            return TaskSchedule.tick(1);
        });
    }
}
