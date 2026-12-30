package net.swofty.type.skyblockgeneric.trapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryGrowth;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/** The hunts of Trevor the Trapper, one at a time for every player. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Trapper {
    public static final long HUNT_MS = 10 * 60_000;
    public static final long COOLDOWN_MS = 20_000;
    private static final double PELT_POCALYPSE_MULTIPLIER = 1.5;
    private static final Map<UUID, Hunt> HUNTS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> READY_AT = new ConcurrentHashMap<>();
    private static final Set<UUID> SEARCHING = ConcurrentHashMap.newKeySet();

    public record Hunt(TrapperAnimal animal, long endsAt) {
        public long millisLeft() {
            return Math.max(0, endsAt - System.currentTimeMillis());
        }
    }

    public static @Nullable Hunt huntOf(SkyBlockPlayer player) {
        return HUNTS.get(player.getUuid());
    }

    public static int cooldownSeconds(SkyBlockPlayer player) {
        return (int) Math.ceilDiv(Math.max(0, READY_AT.getOrDefault(player.getUuid(), 0L) - System.currentTimeMillis()), 1000L);
    }

    /** Completes with the animal to hunt, or with null if none could be placed or the player cannot start a hunt now. */
    public static CompletableFuture<@Nullable TrapperAnimal> start(SkyBlockPlayer player) {
        UUID uuid = player.getUuid();
        if (HUNTS.containsKey(uuid) || cooldownSeconds(player) > 0 || !SEARCHING.add(uuid)) {
            return CompletableFuture.completedFuture(null);
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Instance instance = player.getInstance();
        TrapperLocation location = TrapperLocation.values()[random.nextInt(TrapperLocation.values().length)];
        Pos spot = location.randomSpot(random);
        return instance.loadChunk(spot).thenApply(_ -> {
            Pos floor = TrapperLocation.floorAt(instance, spot);
            if (floor == null) return null;
            TrapperAnimal animal = new TrapperAnimal(player, TrapperAnimal.SPECIES.get(random(TrapperAnimal.SPECIES.size())),
                    AnimalRarity.roll(ThreadLocalRandom.current()), location);
            long now = System.currentTimeMillis();
            HUNTS.put(uuid, new Hunt(animal, now + HUNT_MS));
            READY_AT.put(uuid, now + COOLDOWN_MS);
            animal.setInstance(instance, floor);
            return animal;
        }).whenComplete((_, _) -> SEARCHING.remove(uuid));
    }

    private static int random(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }

    /** Ends the hunt when its time is up or its owner is gone. */
    static boolean isStillHunted(TrapperAnimal animal) {
        SkyBlockPlayer owner = animal.getOwner();
        Hunt hunt = huntOf(owner);
        if (hunt == null || hunt.animal() != animal) return false;
        if (owner.isOnline() && owner.getInstance() == animal.getInstance() && hunt.millisLeft() > 0) return true;
        HUNTS.remove(owner.getUuid(), hunt);
        if (hunt.millisLeft() == 0) owner.sendMessage("<c>You ran out of time and the animal disappeared!");
        return false;
    }

    static void onDeath(TrapperAnimal animal, boolean killedByOwner) {
        SkyBlockPlayer owner = animal.getOwner();
        Hunt hunt = huntOf(owner);
        if (hunt == null || hunt.animal() != animal || !HUNTS.remove(owner.getUuid(), hunt)) return;

        int pelts = pelts(owner, animal.getRarity());
        Pelts.add(owner, pelts);
        AccessoryGrowth.collectPelts(owner, pelts);
        owner.sendMessage(killedByOwner ? "<a>Killing the animal rewarded you <5>{} pelts</5>."
                : "<a>Your mob died randomly, you are rewarded <5>{} pelts</5>.", pelts);
        owner.sendMessage("<a>Return to the Trapper soon to get a new animal to hunt!");
    }

    static int pelts(SkyBlockPlayer player, AnimalRarity rarity) {
        int pelts = rarity.getPelts();
        if (CrimsonEquipment.getWorn(player).contains(ItemType.PELT_BELT)) pelts++;
        if (player.getStatistics().getActiveAccessories().contains(ItemType.JAKE_PLUSHIE)) pelts++;
        double total = pelts * AccessoryGrowth.peltMultiplier(player);
        if (ElectionManager.isPerkActive(SkyBlockMayor.Perk.PELT_POCALYPSE)) total *= PELT_POCALYPSE_MULTIPLIER;
        int certain = (int) total;
        return certain + (ThreadLocalRandom.current().nextDouble() < total - certain ? 1 : 0);
    }

    public static boolean isInDesert(SkyBlockPlayer player) {
        if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_THE_FARMING_ISLANDS) return false;
        RegionType region = player.getRegion() == null ? null : player.getRegion().getType();
        return region != RegionType.THE_BARN && region != RegionType.WINDMILL;
    }
}
