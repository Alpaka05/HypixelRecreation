package net.swofty.type.dwarvenmines.king;

import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.List;

/** The seven kings take turns on the throne, each of them reigns for one SkyBlock day. */
public enum DwarvenKing {
    BRAMMOR,
    EMKAM,
    REDROS,
    ERREN,
    THORMYR,
    EMMOR,
    GRANDAN;

    private static final int DAY_OFFSET = 5;

    public static DwarvenKing reigning() {
        return reigningOn(SkyBlockCalendar.getDay());
    }

    static DwarvenKing reigningOn(int dayOfMonth) {
        return values()[(dayOfMonth + DAY_OFFSET) % values().length];
    }

    public String getDisplayName() {
        return "King " + StringUtility.toNormalCase(name());
    }

    void meet(SkyBlockPlayer player) {
        DatapointStringList spokenNpcs = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.SPOKEN_NPCS, DatapointStringList.class);
        List<String> spoken = spokenNpcs.getValue();
        if (spoken.contains(topic())) return;
        spoken.add(topic());
        spokenNpcs.setValue(spoken);
        if (!Arrays.stream(values()).map(DwarvenKing::topic).allMatch(spoken::contains)) return;

        player.addAndUpdateItem(ItemType.KING_TALISMAN);
        player.sendMessage("<7>You have received a <f>King Talisman<7>!");
        player.getAchievementHandler().completeAchievement("skyblock.a_royal_meeting");
    }

    private String topic() {
        return "DwarvenKing:" + name();
    }
}
