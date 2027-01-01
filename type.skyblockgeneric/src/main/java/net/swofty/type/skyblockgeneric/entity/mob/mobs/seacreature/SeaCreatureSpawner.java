package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.commons.ServerType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SeaCreatureSpawner {
    public static final int PLAYER_CAP = 10;
    private static final int SERVER_CAP = 60;
    private static final int GALATEA_CAP = 30;

    private static final Map<String, SeaCreatureProfile> PROFILES = new LinkedHashMap<>();
    private static final Set<SeaCreatureMob> ALIVE = ConcurrentHashMap.newKeySet();

    static {
        WaterSeaCreatures.ALL.forEach(SeaCreatureSpawner::register);
        LavaSeaCreatureProfiles.ALL.forEach(SeaCreatureSpawner::register);
        BayouSeaCreatures.ALL.forEach(SeaCreatureSpawner::register);
    }

    public static void register(SeaCreatureProfile profile) {
        PROFILES.put(profile.id(), profile);
    }

    public static boolean canSpawn(String seaCreatureId) {
        return PROFILES.containsKey(seaCreatureId);
    }

    public static @Nullable SeaCreatureProfile getProfile(String seaCreatureId) {
        return PROFILES.get(seaCreatureId);
    }

    public static boolean hasRoomFor(SkyBlockPlayer angler) {
        int serverCap = HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_GALATEA ? GALATEA_CAP : SERVER_CAP;
        return hasRoom(countTowardsCap(aliveOf(angler.getUuid())), countTowardsCap(ALIVE), serverCap);
    }

    static boolean hasRoom(long ownedByPlayer, long onServer, int serverCap) {
        return ownedByPlayer < PLAYER_CAP && onServer < serverCap;
    }

    private static long countTowardsCap(Iterable<SeaCreatureMob> mobs) {
        long count = 0;
        for (SeaCreatureMob mob : mobs) {
            if (mob.isCountingTowardsCap()) count++;
        }
        return count;
    }

    public static List<SeaCreatureMob> aliveOf(@Nullable UUID owner) {
        return owner == null ? List.of() : ALIVE.stream().filter(mob -> owner.equals(mob.getOwnerUuid())).toList();
    }

    public static @Nullable SeaCreatureMob spawn(SkyBlockPlayer angler, String seaCreatureId, Pos position) {
        return spawnCatch(angler, seaCreatureId, position, 1);
    }

    /** Spawns {@code count} creatures for one catch and announces them once. */
    public static @Nullable SeaCreatureMob spawnCatch(SkyBlockPlayer angler, String seaCreatureId, Pos position, int count) {
        SeaCreatureProfile profile = PROFILES.get(seaCreatureId);
        if (profile == null) {
            Logger.warn("No sea creature profile registered for id={}, no spawn will occur", seaCreatureId);
            return null;
        }

        Instance instance = angler.getInstance();
        if (instance == null) {
            return null;
        }

        SeaCreatureMob caught = null;
        for (int i = 0; i < count; i++) {
            if (profile == WaterSeaCreatures.TADGANG) {
                int gangSize = SeaCreatureAbilities.gangSize();
                SeaCreatureProfile liltad = WaterSeaCreatures.liltad(new AtomicInteger(gangSize));
                for (int member = 0; member < gangSize; member++) {
                    caught = add(liltad, angler.getUuid(), member == 0, instance, position);
                    caught.setRodSlot(angler.getHeldSlot());
                }
            } else {
                caught = add(profile, angler.getUuid(), true, instance, position);
                int reduction = LavaSeaCreatureProfiles.ALL.contains(profile)
                        ? ReforgeBonuses.lavaSeaCreatureReduction(new SkyBlockItem(angler.getItemInMainHand())) : 0;
                if (reduction > 0) caught.reduceHealth(reduction);
                caught.setRodSlot(angler.getHeldSlot());
            }
            angler.getPetData().dispatch(new PetEvent.SeaCreatureSpawned(angler, null, caught));
        }
        announceCatch(angler, profile, instance, count);
        return caught;
    }

    public static @Nullable SeaCreatureMob summon(SeaCreatureMob parent, SeaCreatureProfile profile, Pos position) {
        Instance instance = parent.getInstance();
        return instance == null ? null : add(profile, parent.getOwnerUuid(), false, instance, position);
    }

    static void forget(SeaCreatureMob mob) {
        ALIVE.remove(mob);
    }

    private static SeaCreatureMob add(SeaCreatureProfile profile, @Nullable UUID owner, boolean countingTowardsCap,
                                      Instance instance, Pos position) {
        SeaCreatureMob mob = SeaCreatureMob.create(profile, owner, countingTowardsCap);
        ALIVE.add(mob);
        mob.setInstance(instance, position);
        return mob;
    }

    private static void announceCatch(SkyBlockPlayer angler, SeaCreatureProfile profile, Instance instance, int count) {
        if (profile.catchMessage() == null) {
            angler.sendMessage("<3><l>SEA CREATURE! </l><b>A {} has spawned!", profile.displayName().toUpperCase());
        } else {
            angler.sendMessage("<a>" + profile.catchMessage());
        }

        if (profile == WaterSeaCreatures.REINDRAKE) {
            Text summoned = count > 1
                    ? Text.of("<c><l>WOAH! </l><7>{} <c>summoned <4>TWO Reindrakes <c>from the depths!", angler.getUsername())
                    : Text.of("<c><l>WOAH! </l><7>{} <c>summoned a <4>Reindrake <c>from the depths!", angler.getUsername());
            instance.getPlayers().forEach(player -> player.sendMessage(summoned));
        }
    }
}
