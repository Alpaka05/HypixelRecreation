package net.swofty.type.skyblockgeneric.slayer.gear;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.particle.Particle;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability.SvenPackmasterAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredPassiveAbility;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The abilities of the Spider and Wolf slayer swords. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SlayerAbilities {
    private static final long SMASH_COOLDOWN_PER_STACK_MS = 2_000L;
    /* Hypixel does not publish the reach. */
    private static final double SMASH_REACH = 6;

    private static final Map<UUID, Long> SMASH_READY_AT = new ConcurrentHashMap<>();

    public static List<RegisteredAbility> all() {
        return List.of(
            new RegisteredPassiveAbility("WEBCUTTER", "Webcutter",
                (_, _) -> "<7>This weapon can be used to clear webs left by the <4>Tarantula Broodfather<7>!", List.of()),
            packMentality("PACK_MENTALITY_EDIBLE", 50),
            packMentality("PACK_MENTALITY_SHAMAN", 100),
            packMentality("PACK_MENTALITY_POOCH", 150),
            smash("ME_SMASH_HEAD_EDIBLE", 150, 50_000, 0.10),
            smash("ME_SMASH_HEAD_SHAMAN", 150, 150_000, 0.10),
            smash("ME_SMASH_HEAD_POOCH", 200, 300_000, 0.25));
    }

    private static RegisteredAbility packMentality(String id, int percent) {
        return new RegisteredPassiveAbility(id, "Pack Mentality",
            (_, _) -> "<7>Deal <c>+" + percent + "% <7>damage against Wolves when wearing a full set of "
                + "<5>Armor of the Pack <7>or <5>Mastiff Armor<7>.", List.of());
    }

    private static RegisteredAbility smash(String id, int mana, int damage, double damagePerStack) {
        return new RegisteredAbility(id, "ME SMASH HEAD",
            (_, _) -> "<7>Bonk a Wolf Slayer Boss, removing half of its <c>Bloodfrenzy <7>and interrupting its "
                + "<c>Howl <7>ability. Deals <c>" + StringUtility.commaify(damage) + " <7>damage, increased by <c>"
                + Math.round(damagePerStack * 100) + "% <7>per <c>Bloodfrenzy <7>stack removed. "
                + "<8>Cooldown: <a>2s <8>(per Bloodfrenzy)",
            RegisteredAbility.AbilityActivation.RIGHT_CLICK, 0, new RegisteredAbility.AbilityManaCost(mana),
            (player, _, _, _) -> smash(player, damage, damagePerStack));
    }

    private static boolean smash(SkyBlockPlayer player, int damage, double damagePerStack) {
        SlayerBossMob boss = SlayerService.activeBoss(player.getUuid());
        if (boss == null || !(boss.getAbility() instanceof SvenPackmasterAbility sven)
            || boss.getInstance() != player.getInstance() || boss.getDistance(player) > SMASH_REACH) {
            return false;
        }
        long now = System.currentTimeMillis();
        long left = SMASH_READY_AT.getOrDefault(player.getUuid(), 0L) - now;
        if (left > 0) {
            player.sendMessage("<c>This ability is on cooldown for {}s.", (int) Math.ceil(left / 1000D));
            return false;
        }

        int removed = sven.smash(boss);
        SMASH_READY_AT.put(player.getUuid(), now + removed * SMASH_COOLDOWN_PER_STACK_MS);
        slash(boss);
        boss.damage(new Damage(DamageType.PLAYER_ATTACK, player, player, player.getPosition(),
            (float) smashDamage(damage, damagePerStack, removed)));
        return true;
    }

    static double smashDamage(double damage, double damagePerStack, int removed) {
        return damage * (1 + damagePerStack * removed);
    }

    private static void slash(SlayerBossMob boss) {
        for (int i = 0; i < 8; i++) {
            Vec at = boss.getPosition().asVec().add(Math.cos(i * Math.PI / 4) * 1.5, 1, Math.sin(i * Math.PI / 4) * 1.5);
            boss.sendPacketToViewers(new ParticlePacket(Particle.SWEEP_ATTACK, true, true, at.x(), at.y(), at.z(), 0, 0, 0, 0, 1));
        }
    }
}
