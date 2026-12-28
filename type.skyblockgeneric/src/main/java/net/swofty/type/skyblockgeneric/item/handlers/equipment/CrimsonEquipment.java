package net.swofty.type.skyblockgeneric.item.handlers.equipment;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockInventory;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AbilityDamage;

import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/** The passive effects of the necklaces, cloaks, belts and gloves of the Crimson Isle. */
public final class CrimsonEquipment {
    private static final int PROGRESS_PER_PIECE_BONUS = 1000;
    private static final int MAXIMUM_PIECE_BONUS = 10;
    private static final Set<ItemType> VANQUISHER_SET = EnumSet.of(ItemType.VANQUISHED_MAGMA_NECKLACE,
            ItemType.VANQUISHED_GHAST_CLOAK, ItemType.VANQUISHED_BLAZE_BELT, ItemType.VANQUISHED_GLOWSTONE_GAUNTLET);
    private static final Tag<Boolean> FLAMING_FISTS = Tag.Transient("flaming-fists");

    private CrimsonEquipment() {
    }

    private static SkyBlockInventory inventory(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class).getValue();
    }

    public static Set<ItemType> getWorn(SkyBlockPlayer player) {
        if (SkyBlockDataHandler.getUser(player) == null) return EnumSet.noneOf(ItemType.class);
        SkyBlockInventory inventory = inventory(player);
        Set<ItemType> worn = EnumSet.noneOf(ItemType.class);
        for (UnderstandableSkyBlockItem item : new UnderstandableSkyBlockItem[]{
                inventory.getNecklace(), inventory.getCloak(), inventory.getBelt(), inventory.getGloves()}) {
            if (item != null && item.itemKey() != null) worn.add(item.itemKey());
        }
        return worn;
    }

    public static ItemStatistics getStatistics(SkyBlockPlayer player) {
        Set<ItemType> worn = getWorn(player);
        ItemStatistics.Builder statistics = ItemStatistics.builder();

        if (worn.contains(ItemType.SCOVILLE_BELT) && player.getInstance() != null) {
            long ignited = AbilityDamage.nearbyMobs(player.getInstance(), player.getPosition(), 10).stream()
                    .filter(SkyBlockMob::isOnFire).count();
            statistics.withBase(ItemStatistic.DEFENSE, Math.min(1000D, 50D * ignited));
        }
        if (worn.contains(ItemType.LAVA_SHELL_NECKLACE)) {
            statistics.withMultiplicative(ItemStatistic.HEALTH_REGENERATION, 0D)
                    .withMultiplicative(ItemStatistic.MENDING, 0D);
        }

        ItemStatistics total = statistics.build();
        SkyBlockInventory inventory = inventory(player);
        if (worn.contains(ItemType.VANQUISHED_MAGMA_NECKLACE))
            total = total.addBase(ItemStatistic.CRITICAL_DAMAGE, pieceBonus(inventory.getNecklace()));
        if (worn.contains(ItemType.VANQUISHED_GHAST_CLOAK))
            total = total.addBase(ItemStatistic.DEFENSE, pieceBonus(inventory.getCloak()));
        if (worn.contains(ItemType.VANQUISHED_BLAZE_BELT))
            total = total.addBase(ItemStatistic.STRENGTH, pieceBonus(inventory.getBelt()));
        if (worn.contains(ItemType.VANQUISHED_GLOWSTONE_GAUNTLET))
            total = total.addBase(ItemStatistic.INTELLIGENCE, pieceBonus(inventory.getGloves()));

        if (hasVanquisherBonus(worn)) {
            total = ItemStatistics.add(total, ItemStatistics.builder()
                    .withBase(ItemStatistic.VITALITY, 10D)
                    .withMultiplicative(ItemStatistic.DAMAGE, 1.1D).build());
        }
        return total;
    }

    private static double pieceBonus(UnderstandableSkyBlockItem item) {
        return pieceBonus(new SkyBlockItem(item).getAttributeHandler().getPieceBonusProgress());
    }

    public static double pieceBonus(int progress) {
        return Math.min(MAXIMUM_PIECE_BONUS, progress / PROGRESS_PER_PIECE_BONUS);
    }

    private static boolean hasVanquisherBonus(Set<ItemType> worn) {
        return worn.containsAll(VANQUISHER_SET)
                && HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_CRIMSON_ISLE;
    }

    public static float modifyIncomingDamage(SkyBlockPlayer player, float damage) {
        return hasVanquisherBonus(getWorn(player)) ? damage * 0.9f : damage;
    }

    public static double modifyExplosionDamage(SkyBlockPlayer player, double damage) {
        return getWorn(player).contains(ItemType.IMPLOSION_BELT) ? damage * 1.25 : damage;
    }

    public static boolean reflectsFireball(SkyBlockPlayer player, EntityType projectile) {
        if (projectile != EntityType.FIREBALL && projectile != EntityType.SMALL_FIREBALL) return false;
        Set<ItemType> worn = getWorn(player);
        double chance = worn.contains(ItemType.VANQUISHED_BLAZE_BELT) ? 0.2 : worn.contains(ItemType.BLAZE_BELT) ? 0.1 : 0;
        return ThreadLocalRandom.current().nextDouble() < chance;
    }

    /** The health the worn cloak restores per second. */
    public static double healthPerSecond(Set<ItemType> worn) {
        if (worn.contains(ItemType.VANQUISHED_GHAST_CLOAK)) return 15;
        return worn.contains(ItemType.GHAST_CLOAK) ? 5 : 0;
    }

    public static boolean canReceiveHealing(SkyBlockPlayer player) {
        return !getWorn(player).contains(ItemType.LAVA_SHELL_NECKLACE);
    }

    public static void onMeleeHit(SkyBlockPlayer player, SkyBlockMob mob) {
        if (!getWorn(player).contains(ItemType.FLAMING_FIST) || mob.hasTag(FLAMING_FISTS)) return;
        mob.setTag(FLAMING_FISTS, true);
        MinecraftServer.getSchedulerManager().submitTask(new Supplier<>() {
            private int hits = 0;

            @Override
            public TaskSchedule get() {
                if (mob.isDead() || mob.isRemoved() || hits++ == 10) {
                    mob.removeTag(FLAMING_FISTS);
                    return TaskSchedule.stop();
                }
                mob.getInstance().sendGroupedPacket(new ParticlePacket(Particle.FLAME,
                        mob.getPosition().add(0, 1, 0), new Vec(0.2, 0.2, 0.2), 0, 3));
                AbilityDamage.deal(player, mob, 1000, DamageType.ON_FIRE);
                return TaskSchedule.nextTick();
            }
        });
    }

    public static void onMobKill(SkyBlockPlayer player, SkyBlockMob mob) {
        Set<ItemType> worn = getWorn(player);
        EntityType type = mob.getEntityType();

        if (type == EntityType.MAGMA_CUBE) {
            double creamChance = worn.contains(ItemType.VANQUISHED_MAGMA_NECKLACE) ? 0.2
                    : worn.contains(ItemType.MAGMA_NECKLACE) ? 0.1 : 0;
            if (ThreadLocalRandom.current().nextDouble() < creamChance) {
                player.giveLoot(new SkyBlockItem(ItemType.MAGMA_CREAM), 1, mob.getPosition());
            }
            if (worn.contains(ItemType.VANQUISHED_MAGMA_NECKLACE)) {
                SkyBlockInventory inventory = inventory(player);
                inventory.setNecklace(progressed(inventory.getNecklace()));
            }
        } else if (type == EntityType.GHAST && worn.contains(ItemType.VANQUISHED_GHAST_CLOAK)) {
            SkyBlockInventory inventory = inventory(player);
            inventory.setCloak(progressed(inventory.getCloak()));
        } else if (type == EntityType.BLAZE && worn.contains(ItemType.VANQUISHED_BLAZE_BELT)) {
            SkyBlockInventory inventory = inventory(player);
            inventory.setBelt(progressed(inventory.getBelt()));
        }

        if (worn.contains(ItemType.GAUNTLET_OF_CONTAGION)) contaminate(player, mob);
    }

    public static void onGlowstoneMined(SkyBlockPlayer player) {
        if (!getWorn(player).contains(ItemType.VANQUISHED_GLOWSTONE_GAUNTLET)) return;
        SkyBlockInventory inventory = inventory(player);
        inventory.setGloves(progressed(inventory.getGloves()));
    }

    private static UnderstandableSkyBlockItem progressed(UnderstandableSkyBlockItem equipment) {
        SkyBlockItem item = new SkyBlockItem(equipment);
        int progress = item.getAttributeHandler().getPieceBonusProgress();
        item.getAttributeHandler().setPieceBonusProgress(progress + 1);
        return item.toUnderstandable();
    }

    /** Mobs killed by the blast count as kills themselves, which lets them explode in turn. */
    private static void contaminate(SkyBlockPlayer player, SkyBlockMob mob) {
        Instance instance = mob.getInstance();
        if (instance == null) return;
        Pos position = mob.getPosition();
        double damage = modifyExplosionDamage(player, mob.getBaseStatistics().getOverall(ItemStatistic.HEALTH) * 0.1);
        instance.sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, position.add(0, 1, 0), Vec.ZERO, 0, 1));
        MinecraftServer.getSchedulerManager().scheduleNextTick(() -> AbilityDamage.nearbyMobs(instance, position, 2)
                .forEach(nearby -> AbilityDamage.deal(player, nearby, damage, DamageType.EXPLOSION)));
    }
}
