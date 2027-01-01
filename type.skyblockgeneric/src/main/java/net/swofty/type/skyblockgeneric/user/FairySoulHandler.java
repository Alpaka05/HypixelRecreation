package net.swofty.type.skyblockgeneric.user;

import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBackpacks;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointFairySouls;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.user.fairysouls.FairySoul;
import net.swofty.type.skyblockgeneric.user.fairysouls.FairySoulExchangeLevels;
import net.swofty.type.skyblockgeneric.user.fairysouls.FairySoulZone;

public record FairySoulHandler(SkyBlockPlayer player) {

    public int getFound(FairySoulZone zone) {
        int amount = 0;
        for (Integer id : player.getFairySouls().getAllFairySouls()) {
            FairySoul soul = FairySoul.getFairySoul(id);
            if (soul != null && soul.getZone() == zone) {
                amount++;
            }
        }
        return amount;
    }

    public int getMax(FairySoulZone zone) {
        int amount = 0;
        for (FairySoul soul : FairySoul.getFairySouls()) {
            if (soul.getZone() == zone) {
                amount++;
            }
        }
        return amount;
    }

    public int getTotalFoundFairySouls() {
        return player.getFairySouls().getAllFairySouls().size();
    }

    public boolean canExchange() {
        return player.getFairySouls().getCollectedFairySouls().size() >= 5
                && player.getFairySouls().getNextExchangeLevel() != null;
    }

    public void exchange() {
        DatapointFairySouls.PlayerFairySouls souls = player.getFairySouls();
        FairySoulExchangeLevels level = souls.getNextExchangeLevel();
        souls.exchange();
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.FAIRY_SOULS, DatapointFairySouls.class).setValue(souls);
        player.getSkyBlockExperience().addExperience(SkyBlockLevelCause.getFairySoulExchangeCause(level.ordinal()));

        DatapointBackpacks datapoint = player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BACKPACKS, DatapointBackpacks.class);
        DatapointBackpacks.PlayerBackpacks backpacks = datapoint.getValue();
        backpacks.setUnlockedSlots(backpacks.getUnlockedSlots() + level.getBackpackSlots());
        datapoint.setValue(backpacks);
    }
}
