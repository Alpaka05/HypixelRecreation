package net.swofty.type.skyblockgeneric.user.statistics;

import java.io.File;
import java.util.List;
import java.util.Map;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.blaze.BlingArmorAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.golden_dragon.GoldPowerAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.lion.FirstPounceAbility;
import net.swofty.type.skyblockgeneric.item.pet.PetTestPlayer;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpgradedPetAbilitiesTest {
    private PetTestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void load() throws Exception {
        PetTestPlayer.loadItems();
        for (String family : List.of("darkauction", "armor/blaze")) {
            Map<String, Object> items = YamlFileUtils.loadYaml(new File("../configuration/skyblock/items/" + family + ".yml"));
            ((List<Map<String, Object>>) items.get("items")).forEach(ItemConfigParser::parseItem);
        }
    }

    @BeforeEach
    void join() {
        player = new PetTestPlayer();
    }

    @AfterEach
    void leave() {
        player.leave();
    }

    @Test
    void theBlackCatRaisesTheSpeedCap() {
        double cap = PlayerStatistics.speedCap(player);
        summon(ItemType.BLACK_CAT_PET, 100);
        assertEquals(cap + 100, PlayerStatistics.speedCap(player), 1e-6);
    }

    @Test
    void theLionDoublesFirstStrike() {
        assertEquals(1, FirstPounceAbility.multiplier(player));
        summon(ItemType.LION_PET, 100);
        assertEquals(2, FirstPounceAbility.multiplier(player), 1e-6);
    }

    @Test
    void theGoldenDragonStrengthensGreed() {
        summon(ItemType.GOLDEN_DRAGON_PET, 200);
        GoldPowerAbility ability = new GoldPowerAbility();
        assertEquals(0, ability.getStatistics(player, Rarity.LEGENDARY, 200).getOverall(ItemStatistic.STRENGTH));
        SkyBlockItem sword = new SkyBlockItem(ItemType.MIDAS_SWORD);
        sword.getAttributeHandler().setDarkAuctionPrice(50_000_000);
        player.setItemInMainHand(sword.getItemStack());
        ItemStatistics statistics = ability.getStatistics(player, Rarity.LEGENDARY, 200);
        assertEquals(18, statistics.getOverall(ItemStatistic.STRENGTH), 1e-6, "15 % of 120");
        assertEquals(18, statistics.getOverall(ItemStatistic.DAMAGE), 1e-6);
        assertEquals(1.15, GoldPowerAbility.staffMultiplier(player), 1e-6);
    }

    @Test
    void theBlazeStrengthensBlazeArmor() {
        player.combat = 22;
        PlayerItemOrigin.getFromCache(player.getUuid())
                .put(PlayerItemOrigin.CHESTPLATE, new SkyBlockItem(ItemType.BLAZE_CHESTPLATE));
        ItemStatistics statistics = new BlingArmorAbility().getStatistics(player, Rarity.LEGENDARY, 100);
        assertEquals(66, statistics.getOverall(ItemStatistic.DEFENSE), 1e-6, "40 % of 165");
        assertEquals(1, BlingArmorAbility.auraMultiplier(player));
        summon(ItemType.BLAZE_PET, 100);
        assertEquals(1.4, BlingArmorAbility.auraMultiplier(player), 1e-6);
    }

    @Test
    void theNewPetItemsBoostTheirPet() {
        SkyBlockItem lion = summon(ItemType.LION_PET, 100);
        double strength = statistic(lion, ItemStatistic.STRENGTH);
        hold(lion, ItemType.HEPHAESTUS_REMEDIES);
        assertEquals(strength * 2, statistic(lion, ItemStatistic.STRENGTH), 1e-6);
        hold(lion, ItemType.HEPHAESTUS_RELIC);
        assertEquals(strength * 1.5, statistic(lion, ItemStatistic.STRENGTH), 1e-6);
        hold(lion, ItemType.PET_ITEM_SPOOKY_CUPCAKE);
        assertEquals(strength + 30, statistic(lion, ItemStatistic.STRENGTH), 1e-6);
        hold(lion, ItemType.PET_ITEM_LUCKY_CLOVER);
        assertEquals(7, statistic(lion, ItemStatistic.OVERBLOOM), 1e-6);
        hold(lion, ItemType.POIGNANT_LUCKY_CLOVER);
        assertEquals(13, statistic(lion, ItemStatistic.OVERBLOOM), 1e-6);
    }

    private SkyBlockItem summon(ItemType type, int level) {
        SkyBlockItem pet = player.own(type, Rarity.LEGENDARY, level);
        player.getPetData().setEnabled(type, true);
        return pet;
    }

    private static void hold(SkyBlockItem pet, ItemType item) {
        pet.getAttributeHandler().getPetData().setHeldItem(item);
    }

    private static double statistic(SkyBlockItem pet, ItemStatistic statistic) {
        return pet.getComponent(PetComponent.class).getStatistics(pet).getOverall(statistic);
    }
}
