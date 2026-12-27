package net.swofty.type.skyblockgeneric.slayer.blaze;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import net.swofty.type.skyblockgeneric.slayer.SlayerQuest;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * When an Inferno Demonlord III+ quest brings a mini-boss, by the rules Hypixel's staff gave: a kill
 * has a 20 % chance (30 % with Wolf Slayer 8) once the quest has moved on by 19 % and a second has
 * passed since the last one. On tier IV one in five is the stronger Burningsoul Demon.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class InfernoMiniBosses {
    private static final double CHANCE = 0.2;
    private static final double WOLF_SLAYER_CHANCE = 0.3;
    private static final double STRONGER_CHANCE = 0.2;
    private static final double PROGRESS_BETWEEN = 0.19;
    private static final long MILLIS_BETWEEN = 1_000L;

    private static final Map<UUID, LastSpawn> LAST_SPAWNS = new ConcurrentHashMap<>();

    public static void onQuestKill(SkyBlockPlayer player, SlayerQuest quest, SlayerTierDefinition tier, Pos at) {
        if (quest.type() != SlayerType.INFERNO_DEMONLORD || player.getInstance() == null) {
            return;
        }
        LastSpawn last = LAST_SPAWNS.get(player.getUuid());
        if (last == null || last.questStartedAt() != quest.startedAt()) {
            last = new LastSpawn(quest.startedAt(), 0, 0);
        }
        long now = System.currentTimeMillis();
        double chance = SlayerService.slayerLevel(player, SlayerType.SVEN_PACKMASTER) >= 8 ? WOLF_SLAYER_CHANCE : CHANCE;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        SlayerMiniBossMob.Kind kind = roll(quest.tier().number(),
            (quest.combatXp() - last.combatXp()) / (double) tier.requiredCombatXp(), now - last.at(),
            chance, random.nextDouble(), random.nextDouble());
        if (kind == null) {
            return;
        }
        LAST_SPAWNS.put(player.getUuid(), new LastSpawn(quest.startedAt(), quest.combatXp(), now));
        SlayerMiniBossMob.create(player.getUuid(), kind).setInstance(player.getInstance(), at);
        player.sendMessage("<c><l>SLAYER MINI-BOSS </l><c>{} <c>has spawned!", kind.displayName());
        player.playSound(Sound.sound(Key.key("entity.wither.ambient"), Sound.Source.HOSTILE, 1f, 1.2f));
    }

    static SlayerMiniBossMob.@Nullable Kind roll(int tier, double progressSinceLast, long millisSinceLast,
                                                 double chance, double spawnRoll, double strongerRoll) {
        if (tier < 3 || progressSinceLast < PROGRESS_BETWEEN || millisSinceLast < MILLIS_BETWEEN || spawnRoll >= chance) {
            return null;
        }
        if (tier == 3) {
            return SlayerMiniBossMob.Kind.FLARE_DEMON;
        }
        return strongerRoll < STRONGER_CHANCE ? SlayerMiniBossMob.Kind.BURNINGSOUL_DEMON : SlayerMiniBossMob.Kind.KINDLEHEART_DEMON;
    }

    private record LastSpawn(long questStartedAt, int combatXp, long at) {
    }
}
