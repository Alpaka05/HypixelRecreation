package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.skyblockgeneric.bank.PersonalBankService;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointFairySouls;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTM;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHunting;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSlayer;
import net.swofty.type.skyblockgeneric.hunting.AttributeDefinition;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.FairySoulHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.fairysouls.FairySoul;

import java.util.List;

/** What the Toy Box raises to its maximum on the profile itself. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class CentauriProgress {
    private static final double CATACOMBS_50_XP = 569_809_640;
    private static final int MAX_ATTRIBUTE_LEVEL = 10;
    /** From here on the Golden Dragon's Legendary Treasure does not grow any more. */
    private static final double BANK_BALANCE = 1_000_000_000;

    static void maxCollections(SkyBlockPlayer player) {
        CollectionCategories.getCategories().forEach(category -> {
            for (var collection : category.getCollections()) player.getCollection().set(collection.type(), Integer.MAX_VALUE);
        });
    }

    static void maxSkills(SkyBlockPlayer player) {
        var skills = player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SKILLS, DatapointSkills.class).getValue();
        for (SkillCategories category : SkillCategories.values()) skills.setRaw(player, category, 1_000_000_000D);
    }

    static void maxSlayers(SkyBlockPlayer player) {
        var slayers = player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SLAYER, DatapointSlayer.class).getValue();
        for (SlayerType type : SlayerType.values()) slayers.progress(type).setXp(Integer.MAX_VALUE);
    }

    static void maxCatacombs(SkyBlockPlayer player) {
        var dungeons = player.getDungeonData();
        for (CatacombsMode mode : CatacombsMode.values()) {
            for (CatacombsFloor floor : CatacombsFloor.values()) {
                if (floor.supports(mode)) dungeons.complete(floor, mode, DungeonClassType.BERSERK, 0, 0, 0);
            }
        }
        dungeons.complete(CatacombsFloor.FLOOR_SEVEN, DungeonClassType.BERSERK, CATACOMBS_50_XP, 0);
        player.setDungeonData(dungeons);
    }

    static void maxAttributes(SkyBlockPlayer player) {
        DatapointHunting.HuntingData data = player.getHuntingData();
        for (AttributeDefinition attribute : AttributeRegistry.values()) {
            int missing = attribute.rarity().cumulativeForLevel(MAX_ATTRIBUTE_LEVEL) - data.syphoned(attribute.id());
            if (missing <= 0) continue;
            data.addShards(attribute.id(), missing);
            data.syphon(attribute.id(), missing);
        }
    }

    static void maxFairySouls(SkyBlockPlayer player) {
        DatapointFairySouls.PlayerFairySouls souls = player.getFairySouls();
        List<Integer> found = souls.getAllFairySouls();
        for (FairySoul soul : FairySoul.getFairySouls()) {
            if (!found.contains(soul.getId())) souls.addCollectedFairySouls(soul.getId());
        }
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.FAIRY_SOULS, DatapointFairySouls.class).setValue(souls);
        FairySoulHandler handler = player.getFairySoulHandler();
        while (handler.canExchange()) handler.exchange();
    }

    static void reachHotmTier(SkyBlockPlayer player, int tier) {
        DatapointHOTM.PlayerHOTMData hotm = player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HOTM, DatapointHOTM.class).getValue();
        while (hotm.getTier() < tier) hotm.addExperience(hotm.getNextTierXp() - hotm.getExperience());
    }

    static void maxBank(SkyBlockPlayer player) {
        if (player.isCoop()) {
            Thread.startVirtualThread(() -> PersonalBankService.maximize(player, BANK_BALANCE));
        } else {
            PersonalBankService.maximize(player, BANK_BALANCE);
        }
    }
}
