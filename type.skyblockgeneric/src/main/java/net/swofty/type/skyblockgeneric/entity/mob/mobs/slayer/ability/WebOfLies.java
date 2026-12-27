package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * One Web of Lies: the Broodfather sits still in a nest of cobwebs with egg sacs above it. Sacs that
 * are not broken in time hatch. The owner cannot teleport while sacs are left, and the boss takes no
 * damage until the sacs and everything that hatched are gone.
 */
public final class WebOfLies {
    private static final Map<UUID, WebOfLies> ACTIVE = new ConcurrentHashMap<>();

    /* Hypixel does not publish the hatch time; SkyHanni's samples show sacs at 12 seconds. */
    private static final int HATCH_SECONDS = 12;
    private static final int WEB_RADIUS = 3;
    private static final double SAC_RADIUS = 2.2;
    private static final double SAC_HEIGHT = 2.5;

    private final SlayerBossMob boss;
    private final int tier;
    private final List<EggSacMob> sacs = new CopyOnWriteArrayList<>();
    private final List<SlayerMinionMob> hatchlings = new CopyOnWriteArrayList<>();
    private final Set<BlockVec> webs = ConcurrentHashMap.newKeySet();
    private Instance instance;

    WebOfLies(SlayerBossMob boss, int tier) {
        this.boss = boss;
        this.tier = tier;
    }

    static int sacCount(int tier) {
        return tier - 1;
    }

    static int hitsPerSac(int tier) {
        return (tier - 2) * 3;
    }

    /** Teleport abilities fail for a player whose Broodfather still guards egg sacs. */
    public static boolean blocksTeleport(SkyBlockPlayer player) {
        WebOfLies web = ACTIVE.get(player.getUuid());
        return web != null && !web.sacs.isEmpty();
    }

    /** Clears one cobweb of any active nest. */
    public static boolean cutWeb(Instance instance, Point position) {
        BlockVec block = position.asBlockVec();
        for (WebOfLies web : ACTIVE.values()) {
            if (web.instance == instance && web.webs.remove(block)) {
                web.clear(block);
                return true;
            }
        }
        return false;
    }

    void start() {
        instance = boss.getInstance();
        ACTIVE.put(boss.getOwnerUuid(), this);
        boss.setFrozen(true);
        spinWebs();

        Pos centre = boss.getPosition();
        int count = sacCount(tier);
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            EggSacMob[] sac = new EggSacMob[1];
            sac[0] = new EggSacMob(hitsPerSac(tier), HATCH_SECONDS, () -> sacs.remove(sac[0]));
            sacs.add(sac[0]);
            sac[0].setInstance(instance,
                centre.add(Math.cos(angle) * SAC_RADIUS, SAC_HEIGHT, Math.sin(angle) * SAC_RADIUS));
        }
        instance.playSound(Sound.sound(Key.key("entity.spider.ambient"), Sound.Source.HOSTILE, 2f, 0.5f), centre);
    }

    /** Runs once a second. Returns whether the phase is over. */
    boolean tick() {
        for (EggSacMob sac : sacs) {
            if (sac.countDown()) {
                sacs.remove(sac);
                hatch(sac.getPosition());
                sac.remove();
            }
        }
        hatchlings.removeIf(hatchling -> hatchling.isDead() || hatchling.isRemoved());
        return sacs.isEmpty() && hatchlings.isEmpty();
    }

    void end() {
        ACTIVE.remove(boss.getOwnerUuid(), this);
        sacs.forEach(EggSacMob::remove);
        sacs.clear();
        hatchlings.forEach(SlayerMinionMob::despawnQuietly);
        hatchlings.clear();
        webs.forEach(this::clear);
        webs.clear();
        boss.setFrozen(false);
    }

    List<EggSacMob> sacs() {
        return sacs;
    }

    List<SlayerMinionMob> hatchlings() {
        return hatchlings;
    }

    private void hatch(Pos position) {
        SlayerMinionMob hatchling = SlayerMinionMob.create(boss.getOwnerUuid(), hatchlingProfile(tier));
        hatchlings.add(hatchling);
        hatchling.setInstance(instance, position);
    }

    static SlayerMinionMob.SlayerMinionProfile hatchlingProfile(int tier) {
        return tier >= 5
            ? new SlayerMinionMob.SlayerMinionProfile("Primordial Minion", 186, EntityType.SILVERFISH,
                1_500_000, 2_000, 130, List.of(MobType.ARTHROPOD), new OtherLoot(279, 62, 204))
            : new SlayerMinionMob.SlayerMinionProfile("Primordial Hatchling", 87, EntityType.SILVERFISH,
                250_000, 150, 130, List.of(MobType.ARTHROPOD), new OtherLoot(130, 29, 95));
    }

    private void spinWebs() {
        BlockVec centre = boss.getPosition().asBlockVec();
        for (int x = -WEB_RADIUS; x <= WEB_RADIUS; x++) {
            for (int z = -WEB_RADIUS; z <= WEB_RADIUS; z++) {
                double distance = new Vec(x, 0, z).length();
                if (distance < 1.5 || distance > WEB_RADIUS + 0.2) {
                    continue;
                }
                BlockVec block = centre.add(x, 0, z);
                if (instance.isChunkLoaded(block) && instance.getBlock(block).air()
                    && instance.getBlock(block.sub(0, 1, 0)).solid()) {
                    webs.add(block);
                    instance.setBlock(block, Block.COBWEB);
                }
            }
        }
    }

    private void clear(BlockVec block) {
        if (instance.isChunkLoaded(block) && instance.getBlock(block).compare(Block.COBWEB)) {
            instance.setBlock(block, Block.AIR);
        }
    }
}
