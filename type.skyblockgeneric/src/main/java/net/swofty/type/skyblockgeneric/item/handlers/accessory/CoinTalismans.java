package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.ItemEntity;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The Talisman of Coins and its upgrades, which drop coins next to their owner on public islands. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CoinTalismans {
    private static final double PICKUP_DISTANCE = 1.5;
    private static final int SPAWN_RADIUS = 4;
    private static final Duration LIFETIME = Duration.ofSeconds(30);
    private static final double STOCK_CHANCE = 0.001;

    /** Hypixel only says "occasionally"; one pile a minute, with an amount per tier. */
    static int coins(Set<ItemType> active) {
        if (active.contains(ItemType.RELIC_OF_COINS)) return 200;
        if (active.contains(ItemType.ARTIFACT_OF_COINS)) return 100;
        if (active.contains(ItemType.RING_OF_COINS)) return 50;
        return active.contains(ItemType.COIN_TALISMAN) ? 20 : 0;
    }

    static void spawn(SkyBlockPlayer player) {
        Set<ItemType> active = player.getStatistics().getActiveAccessories();
        int coins = coins(active);
        if (coins == 0 || player.getInstance() == null || HypixelConst.isIslandServer() || HypixelConst.isGarden()) return;

        ThreadLocalRandom random = ThreadLocalRandom.current();
        boolean stock = active.contains(ItemType.RELIC_OF_COINS) && random.nextDouble() < STOCK_CHANCE;
        Pos position = player.getPosition().add(random.nextInt(-SPAWN_RADIUS, SPAWN_RADIUS + 1), 1,
                random.nextInt(-SPAWN_RADIUS, SPAWN_RADIUS + 1));
        if (!player.getInstance().getBlock(position).air()) return;

        ItemEntity pile = new ItemEntity(stock ? new SkyBlockItem(ItemType.STOCK_OF_STONKS).getItemStack()
                : ItemStack.of(Material.GOLD_NUGGET));
        pile.setPickable(false);
        pile.setMergeable(false);
        pile.scheduleRemove(LIFETIME);
        pile.setAutoViewable(false);
        pile.setInstance(player.getInstance(), position).thenRun(() -> pile.addViewer(player));
        pile.scheduler().submitTask(() -> {
            if (pile.isRemoved() || player.getInstance() != pile.getInstance()) {
                pile.remove();
                return TaskSchedule.stop();
            }
            if (player.getPosition().distance(pile.getPosition()) > PICKUP_DISTANCE) return TaskSchedule.tick(5);
            pile.remove();
            if (stock) player.addAndUpdateItem(ItemType.STOCK_OF_STONKS);
            else player.addCoins(coins);
            return TaskSchedule.stop();
        });
    }
}
