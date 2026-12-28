package net.swofty.type.skyblockgeneric.accessory;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.network.packet.server.play.SpawnPositionPacket;
import net.minestom.server.network.packet.server.play.data.WorldPos;
import net.swofty.commons.ServerType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.generic.entity.InteractionEntity;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.commons.skyblock.item.ItemType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class SpiderRelics {
    private static final int COINS_PER_RELIC = 10_000;
    private static final int COMPLETION_COINS = 30_000;
    private static final String REWARD_CLAIMED = "reward";
    private static final float HITBOX_SIZE = 0.7f;

    public static final List<BlockVec> RELICS = List.of(
            new BlockVec(-384, 89, -225),
            new BlockVec(-372, 89, -242),
            new BlockVec(-355, 86, -213),
            new BlockVec(-354, 73, -285),
            new BlockVec(-348, 65, -202),
            new BlockVec(-342, 122, -253),
            new BlockVec(-342, 89, -221),
            new BlockVec(-328, 50, -238),
            new BlockVec(-317, 69, -273),
            new BlockVec(-313, 58, -250),
            new BlockVec(-311, 69, -251),
            new BlockVec(-303, 71, -318),
            new BlockVec(-300, 51, -254),
            new BlockVec(-300, 50, -218),
            new BlockVec(-296, 37, -270),
            new BlockVec(-284, 49, -234),
            new BlockVec(-275, 64, -272),
            new BlockVec(-274, 100, -178),
            new BlockVec(-272, 48, -291),
            new BlockVec(-254, 57, -279),
            new BlockVec(-236, 51, -239),
            new BlockVec(-225, 70, -316),
            new BlockVec(-217, 58, -304),
            new BlockVec(-188, 80, -346),
            new BlockVec(-183, 68, -283),
            new BlockVec(-183, 51, -252),
            new BlockVec(-178, 136, -297),
            new BlockVec(-147, 83, -335)
    );

    private SpiderRelics() {
    }

    public static void init() {
        for (int index = 0; index < RELICS.size(); index++) {
            String relic = String.valueOf(index);
            new InteractionEntity(HITBOX_SIZE, HITBOX_SIZE, (player, _) -> find((SkyBlockPlayer) player, relic))
                    .setInstance(HypixelConst.getInstanceContainer(), RELICS.get(index).add(0.5, 0, 0.5));
        }
    }

    private static void find(SkyBlockPlayer player, String relic) {
        if (!ClaimedAccessories.has(player, ItemType.ARCHAEOLOGIST_COMPASS)) {
            player.sendMessage("<c>You should speak to the Archaeologist first!");
            return;
        }
        DatapointStringList found = datapoint(player);
        if (found.getValue().contains(relic)) {
            player.sendMessage(hasFoundAll(player) ? "<c>You've already found all the relics!" : "<c>You've already found this relic!");
            return;
        }
        List<String> relics = new ArrayList<>(found.getValue());
        relics.removeIf(String::isBlank);
        relics.add(relic);
        found.setValue(relics);
        player.addCoins(COINS_PER_RELIC);
        player.playSuccessSound();
        player.sendMessage("<6>+{:,} Coins! <7>(<a>{}<7>/<a>{} Relics<7>)", COINS_PER_RELIC, relics.size(), RELICS.size());
    }

    public static boolean hasFoundAll(SkyBlockPlayer player) {
        return countFound(player) >= RELICS.size();
    }

    private static long countFound(SkyBlockPlayer player) {
        return datapoint(player).getValue().stream().filter(relic -> !relic.isBlank() && !relic.equals(REWARD_CLAIMED)).count();
    }

    public static List<String> lore(SkyBlockItem item, @Nullable SkyBlockPlayer player) {
        return List.of("", "<7>Relics Found: <b>" + (player == null ? 0 : countFound(player)) + "<8>/" + RELICS.size());
    }

    public static void pointToNearest(SkyBlockPlayer player, SkyBlockItem compass) {
        if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_SPIDERS_DEN) return;
        nearestMissing(datapoint(player).getValue(), player.getPosition()).ifPresent(relic -> player.sendPacket(
                new SpawnPositionPacket(new WorldPos(player.getInstance().getDimensionName(), relic), 0, 0)));
    }

    static Optional<BlockVec> nearestMissing(List<String> found, Point position) {
        return IntStream.range(0, RELICS.size()).filter(index -> !found.contains(String.valueOf(index)))
                .mapToObj(RELICS::get).min(Comparator.comparingDouble(relic -> relic.distanceSquared(position)));
    }

    /** The bonus for the whole collection, paid once. */
    public static void claimReward(SkyBlockPlayer player) {
        DatapointStringList found = datapoint(player);
        if (!hasFoundAll(player) || found.getValue().contains(REWARD_CLAIMED)) return;
        List<String> relics = new ArrayList<>(found.getValue());
        relics.add(REWARD_CLAIMED);
        found.setValue(relics);
        player.addCoins(COMPLETION_COINS);
        player.playSuccessSound();
        player.sendMessage("<6>+{:,} Coins!", COMPLETION_COINS);
    }

    private static DatapointStringList datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SPIDER_RELICS, DatapointStringList.class);
    }
}
