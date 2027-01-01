package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.dungeons.catacombs.CatacombsLevels;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** A veil that pays for every hit with Vitality. Its cooldown starts when it comes down. */
public final class CreeperVeilAbility extends RegisteredAbility {
    private static final String ID = "CREEPER_VEIL";
    private static final int COOLDOWN_TICKS = 200;
    private static final int VITALITY_COST = 30;
    private static final double LAYER_DAMAGE = 1_000;
    private static final long DURATION_MS = 10_000;
    private static final int EFFECT_TICKS = 5;
    private static final float KNOCKBACK = 0.2f;
    private static final Tag<Long> VEIL_ENDS_AT = Tag.Transient("creeper_veil");

    public CreeperVeilAbility() {
        super(ID, "Creeper Veil", (_, _) -> """
                        <7>Spawns a layered veil that negates damage for <a>10s<7>, as follows:

                        <8>➤ <7>Lose a layer on hit, consuming <4>30♨ Vitality <7>and block up to <c>1,000 <7>damage.
                        <8>➤ <7>The damage blocked scales with your <5>Dungeon Stat Boost <7>while in <c>The Catacombs<7>.
                        <8>➤ <7>When the damage exceeds a layer's limit, another layer is consumed, until all damage is accounted for.
                        <8>➤ <7>When you run out of <4>♨ Vitality<7>, consume all <4>♨ Vitality <7>and take slight knockback.
                        <8>➤ <7>You cannot attack or regenerate <4>♨ Vitality <7>while the veil is up.

                        <e><l>RIGHT CLICK </l><7>while active to deactivate. Cooldown is halved on deactivation.""",
                AbilityActivation.RIGHT_CLICK, COOLDOWN_TICKS, new AbilityVitalityCost(VITALITY_COST),
                (player, _, _, _) -> {
                    raise(player);
                    return true;
                });
    }

    public static boolean isVeiled(SkyBlockPlayer player) {
        Long endsAt = player.getTag(VEIL_ENDS_AT);
        return endsAt != null && System.currentTimeMillis() < endsAt;
    }

    /** Whether the veil takes the whole hit. The one that uses up the last Vitality still does. */
    public static boolean blocks(SkyBlockPlayer player, float damage) {
        if (!isVeiled(player)) return false;
        float cost = vitalityFor(damage, player.isInsideDungeon()
                ? CatacombsLevels.statBoost(player.getDungeonData().catacombsLevel()) : 0);
        boolean holds = player.getVitality() >= cost;
        player.spendVitality(cost);
        player.playSound(Sound.sound(Key.key("entity.zombie.attack_iron_door"), Sound.Source.PLAYER, 0.5f, 2f));
        if (!holds) {
            double yaw = Math.toRadians(player.getPosition().yaw());
            player.takeKnockback(KNOCKBACK, -Math.sin(yaw), Math.cos(yaw));
            drop(player, 0);
        }
        return true;
    }

    static float vitalityFor(float damage, double dungeonBoostPercent) {
        return (float) Math.max(1, Math.ceil(damage / (LAYER_DAMAGE * (1 + dungeonBoostPercent / 100)))) * VITALITY_COST;
    }

    @Override
    public boolean recast(SkyBlockPlayer player) {
        if (!isVeiled(player)) return false;
        drop(player, COOLDOWN_TICKS * 50L / 2);
        return true;
    }

    private static void raise(SkyBlockPlayer player) {
        long endsAt = System.currentTimeMillis() + DURATION_MS;
        player.setTag(VEIL_ENDS_AT, endsAt);
        player.playSound(Sound.sound(Key.key("entity.creeper.primed"), Sound.Source.PLAYER, 1f, 1f));
        player.scheduler().submitTask(() -> {
            Long current = player.getTag(VEIL_ENDS_AT);
            if (current == null || current != endsAt) return TaskSchedule.stop();
            if (!isVeiled(player)) {
                drop(player, 0);
                return TaskSchedule.stop();
            }
            player.sendPacketToViewersAndSelf(new ParticlePacket(Particle.ELECTRIC_SPARK,
                    player.getPosition().add(0, 1, 0), new Vec(0.6, 0.8, 0.6), 0f, 12));
            return TaskSchedule.tick(EFFECT_TICKS);
        });
    }

    private static void drop(SkyBlockPlayer player, long cooldownPassedMs) {
        player.removeTag(VEIL_ENDS_AT);
        player.getAbilityHandler().startCooldown(ItemType.WITHER_CLOAK, ID, cooldownPassedMs);
    }
}
