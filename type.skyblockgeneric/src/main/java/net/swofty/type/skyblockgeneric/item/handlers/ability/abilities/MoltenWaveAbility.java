package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.golden_dragon.GoldPowerAbility;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.type.generic.entity.FloatingBlockEntity;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class MoltenWaveAbility extends RegisteredAbility {
    private static final double SCALING = 0.3;
    private static final int LENGTH = 14;
    private static final double HALF_WIDTH = 2;
    private static final int BASE_DAMAGE = 6_000;
    private static final long REGULAR_PRICE_CAP = 100_000_000L;
    private static final int REGULAR_BONUS = 26_000;
    private static final long FRAGGED_PRICE_CAP = 500_000_000L;
    private static final int FRAGGED_BONUS = 34_000;
    private static final int BLOCK_LIFETIME_TICKS = 10;

    public MoltenWaveAbility(String id, boolean fragged) {
        super(id, "Molten Wave",
                (_, item) -> "<7>Cast a wave of molten gold in the direction you are facing! Deals up to <c>"
                        + StringUtility.commaify(damage(item.getAttributeHandler().getDarkAuctionPrice(), fragged, 1)) + " <7>damage.",
                AbilityActivation.RIGHT_CLICK, 20, new AbilityManaCost(500),
                (player, item, _, _) -> cast(player, item, fragged));
    }

    static int damage(long pricePaid, boolean fragged, double greedMultiplier) {
        double bonus = REGULAR_BONUS * (double) Math.min(pricePaid, REGULAR_PRICE_CAP) / REGULAR_PRICE_CAP;
        if (fragged && pricePaid > REGULAR_PRICE_CAP) {
            double share = (double) (Math.min(pricePaid, FRAGGED_PRICE_CAP) - REGULAR_PRICE_CAP) / (FRAGGED_PRICE_CAP - REGULAR_PRICE_CAP);
            bonus += (FRAGGED_BONUS - REGULAR_BONUS) * share;
        }
        return BASE_DAMAGE + (int) (bonus * greedMultiplier);
    }

    private static boolean cast(SkyBlockPlayer player, SkyBlockItem item, boolean fragged) {
        Instance instance = player.getInstance();
        Pos origin = player.getPosition();
        Vec forward = origin.withPitch(0).direction();
        if (isBlocked(instance, origin.add(forward))) return false;

        double damage = AbilityDamage.initial(player, damage(item.getAttributeHandler().getDarkAuctionPrice(), fragged,
                GoldPowerAbility.staffMultiplier(player)), SCALING);
        Vec side = new Vec(-forward.z(), 0, forward.x());
        Set<SkyBlockMob> alreadyHit = new HashSet<>();
        AtomicInteger distance = new AtomicInteger();
        MinecraftServer.getSchedulerManager().submitTask(() -> {
            Pos center = origin.add(forward.mul(distance.incrementAndGet()));
            if (distance.get() > LENGTH || !player.isOnline() || isBlocked(instance, center)) return TaskSchedule.stop();

            for (int offset = -1; offset <= 1; offset++) {
                Entity gold = new FloatingBlockEntity(Block.GOLD_BLOCK, 0.9f, instance, center.add(side.mul(offset)).withView(0, 0));
                gold.scheduler().scheduleTask(gold::remove, TaskSchedule.tick(BLOCK_LIFETIME_TICKS), TaskSchedule.stop());
            }
            AbilityDamage.hitAll(player, AbilityDamage.mobsWithin(instance, center, HALF_WIDTH).stream()
                    .filter(alreadyHit::add).toList(), damage, "Molten Wave");
            return TaskSchedule.nextTick();
        });
        return true;
    }

    private static boolean isBlocked(Instance instance, Pos position) {
        if (!instance.isChunkLoaded(position)) return true;
        Block block = instance.getBlock(position);
        return block.solid() || block.key().value().endsWith("carpet");
    }
}
