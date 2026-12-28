package net.swofty.type.skyblockgeneric.community;

import lombok.experimental.UtilityClass;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@UtilityClass
public class CommunityShop {
    private static final int FAME_PER_GEM = 200;

    public static boolean spendBits(SkyBlockPlayer player, int bits) {
        if (player.getBits() < bits) return false;
        player.removeBits(bits);
        addFame(player, bits);
        return true;
    }

    public static boolean spendGems(SkyBlockPlayer player, int gems) {
        if (player.getGems() < gems) return false;
        if (gems == 0) return true;
        player.removeGems(gems);
        addFame(player, (long) gems * FAME_PER_GEM);
        return true;
    }

    public static long getFame(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.FAME, DatapointLong.class).getValue();
    }

    public static FameRank getRank(SkyBlockPlayer player) {
        return FameRank.of(getFame(player));
    }

    private static void addFame(SkyBlockPlayer player, long amount) {
        FameRank before = getRank(player);
        // Bits that were already earned keep their value, only what is still in the pool grows with the rank
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.FAME, DatapointLong.class).setValue(getFame(player) + amount);
        FameRank after = getRank(player);
        if (after == before) return;
        DatapointInteger available = player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BITS_AVAILABLE, DatapointInteger.class);
        available.setValue((int) Math.round(available.getValue() * after.getBitsMultiplier() / before.getBitsMultiplier()));
    }
}
