package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import lombok.Getter;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;

import java.util.List;
import java.util.function.Supplier;

/** The five Crimson Isle minibosses with their stats after Hypixel's 2026 mob level rework. */
@Getter
public enum CrimsonMiniboss {
    BLADESOUL("Bladesoul", "BLADESOUL_200", EntityType.WITHER_SKELETON, Material.WITHER_SKELETON_SKULL,
            477, 50_000_000, 3_000, new OtherLoot(3_577, 1_192, 1_431), 25,
            List.of(MobType.WITHER, MobType.SKELETAL, MobType.ARCANE),
            new Arena(-330, 80, -545, -257, 107, -486), new Pos(-294.5, 83, -517.5), BladesoulMob::new),
    MAGE_OUTLAW("Mage Outlaw", "MAGE_OUTLAW_200", EntityType.PLAYER, Material.PLAYER_HEAD,
            515, 70_000_000, 4_000, new OtherLoot(3_862, 1_287, 1_545), 25,
            List.of(MobType.HUMANOID, MobType.ARCANE),
            new Arena(-200, 98, -878, -162, 116, -843), null, MageOutlawMob::new),
    BARBARIAN_DUKE_X("Barbarian Duke X", "BARBARIAN_DUKE_X_200", EntityType.PLAYER, Material.PLAYER_HEAD,
            486, 70_000_000, 2_500, new OtherLoot(3_645, 1_215, 1_458), 25,
            List.of(MobType.HUMANOID, MobType.ANIMAL),
            new Arena(-550, 101, -918, -522, 131, -890), new Pos(-534.5, 117, -903.5), BarbarianDukeMob::new),
    ASHFANG("Ashfang", "ASHFANG_200", EntityType.BLAZE, Material.BLAZE_POWDER,
            508, 50_000_000, 5_000, new OtherLoot(3_810, 1_270, 1_524), 50,
            List.of(MobType.INFERNAL, MobType.ARCANE),
            new Arena(-507, 131, -1035, -462, 155, -955), new Pos(-484.5, 137, -1015.5), AshfangMob::new),
    MAGMA_BOSS("Magma Boss", "MAGMA_CUBE_BOSS_100", EntityType.MAGMA_CUBE, Material.MAGMA_CREAM,
            523, 160_000_000, 2_000, new OtherLoot(3_922, 1_307, 1_569), 50,
            List.of(MobType.CUBIC, MobType.INFERNAL),
            new Arena(-442, 59, -851, -318, 90, -751), null, MagmaBossMob::new) {
        /** The Magma Boss follows the clock: its two-minute spawns fall at the same moment on every server. */
        @Override
        public long nextSpawnAt(long defeatedAt) {
            return (defeatedAt / RESPAWN_MILLIS + 1) * RESPAWN_MILLIS;
        }
    };

    public static final long RESPAWN_MILLIS = 120_000L;
    private static final Pos MAGMA_POOL = new Pos(-368, 0, -804);

    private final String displayName;
    private final String mobId;
    private final EntityType entityType;
    private final Material icon;
    private final int level;
    private final double health;
    private final double damage;
    private final OtherLoot otherLoot;
    private final int crimsonEssence;
    private final List<MobType> mobTypes;
    private final Arena arena;
    private final Pos spawn;
    private final Supplier<CrimsonMinibossMob> factory;

    CrimsonMiniboss(String displayName, String mobId, EntityType entityType, Material icon, int level,
                    double health, double damage, OtherLoot otherLoot, int crimsonEssence, List<MobType> mobTypes,
                    Arena arena, Pos spawn, Supplier<CrimsonMinibossMob> factory) {
        this.displayName = displayName;
        this.mobId = mobId;
        this.entityType = entityType;
        this.icon = icon;
        this.level = level;
        this.health = health;
        this.damage = damage;
        this.otherLoot = otherLoot;
        this.crimsonEssence = crimsonEssence;
        this.mobTypes = mobTypes;
        this.arena = arena;
        this.spawn = spawn;
        this.factory = factory;
    }

    public long nextSpawnAt(long defeatedAt) {
        return defeatedAt + RESPAWN_MILLIS;
    }

    /** Column the boss spawns in; its height is only final once the chunk is loaded, see {@link #spawnPosition}. */
    public Pos spawnColumn() {
        if (spawn != null) return spawn;
        return this == MAGMA_BOSS ? MAGMA_POOL.withY(arena.minY()) : arena.center().withY(arena.minY());
    }

    /** Where the boss appears. Bosses without a known height stand on the floor of their arena. */
    public Pos spawnPosition(Instance instance) {
        if (spawn != null) return spawn;
        Pos column = spawnColumn();
        Double floor = arena.floorBelow(instance, column.x(), column.z(), arena.maxY());
        return column.withY(floor == null ? arena.minY() + 2 : floor);
    }

    public record Arena(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        public boolean contains(Point point) {
            return contains(point, 0);
        }

        public boolean contains(Point point, double margin) {
            return point.x() >= minX - margin && point.x() <= maxX + 1 + margin
                    && point.y() >= minY - margin && point.y() <= maxY + 1 + margin
                    && point.z() >= minZ - margin && point.z() <= maxZ + 1 + margin;
        }

        public Pos center() {
            return new Pos((minX + maxX + 1) / 2D, (minY + maxY + 1) / 2D, (minZ + maxZ + 1) / 2D);
        }

        public Pos clamp(Point point, double inset) {
            return new Pos(Math.clamp(point.x(), minX + inset, maxX + 1 - inset), point.y(),
                    Math.clamp(point.z(), minZ + inset, maxZ + 1 - inset));
        }

        /** Height of the first floor (solid or liquid, with air above) at or below {@code fromY}, or null. */
        public Double floorBelow(Instance instance, double x, double z, double fromY) {
            Pos column = new Pos(x, minY, z);
            if (!instance.isChunkLoaded(column)) return null;
            boolean airAbove = false;
            for (int y = (int) Math.min(Math.floor(fromY), maxY); y >= minY; y--) {
                var block = instance.getBlock(column.withY(y));
                if (block.solid() || block.liquid()) {
                    if (airAbove) return y + 1D;
                } else {
                    airAbove = true;
                }
            }
            return null;
        }
    }
}
