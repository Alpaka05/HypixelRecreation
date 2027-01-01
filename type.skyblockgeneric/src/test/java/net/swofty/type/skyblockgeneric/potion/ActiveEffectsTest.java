package net.swofty.type.skyblockgeneric.potion;

import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.components.InteractableComponent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePotionData.PotionData;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.gui.inventories.GUINewYearCakeBag;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.community.BoosterCookies;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static net.swofty.type.skyblockgeneric.potion.BuffTestWorld.stat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActiveEffectsTest {
    private static final long HOUR = 3_600_000L;
    private HypixelTypeLoader originalTypeLoader;
    private BuffTestWorld.TestPlayer player;

    @BeforeAll
    static void initialize() throws Exception {
        BuffTestWorld.initialize();
    }

    @BeforeEach
    void join() {
        originalTypeLoader = BuffTestWorld.enter(ServerType.SKYBLOCK_CRIMSON_ISLE);
        player = BuffTestWorld.player(BuffTestWorld.instance(), new Pos(0, 40, 0));
    }

    @AfterEach
    void leave() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void potionsOfAKindDoNotStackAndTheStrongerOneStays() {
        double before = stat(player, ItemStatistic.STRENGTH);
        drink("STRENGTH", 8);
        assertEquals(before + 75, stat(player, ItemStatistic.STRENGTH), 0.01);
        drink("STRENGTH", 8);
        drink("STRENGTH", 3);
        assertEquals(before + 75, stat(player, ItemStatistic.STRENGTH), 0.01);
    }

    @Test
    void theGodPotionGrantsTheSumsOfHypixel() {
        double strength = stat(player, ItemStatistic.STRENGTH);
        double critDamage = stat(player, ItemStatistic.CRITICAL_DAMAGE);
        double trueDefense = stat(player, ItemStatistic.TRUE_DEFENSE);
        double defense = stat(player, ItemStatistic.DEFENSE);
        double intelligence = stat(player, ItemStatistic.INTELLIGENCE);
        double speed = stat(player, ItemStatistic.SPEED);
        double wisdom = stat(player, ItemStatistic.COMBAT_WISDOM);
        double magicFind = stat(player, ItemStatistic.MAGIC_FIND);

        useHeld(ItemType.GOD_POTION);

        assertEquals(strength + 98.75, stat(player, ItemStatistic.STRENGTH), 0.01);
        assertEquals(critDamage + 80, stat(player, ItemStatistic.CRITICAL_DAMAGE), 0.01);
        assertEquals(trueDefense + 20, stat(player, ItemStatistic.TRUE_DEFENSE), 0.01);
        assertEquals(defense + 66, stat(player, ItemStatistic.DEFENSE), 0.01);
        assertEquals(intelligence + 100, stat(player, ItemStatistic.INTELLIGENCE), 0.01);
        assertEquals(speed + 228, stat(player, ItemStatistic.SPEED), 0.01);
        assertEquals(wisdom + 30, stat(player, ItemStatistic.COMBAT_WISDOM), 0.01);
        assertEquals(magicFind + 10, stat(player, ItemStatistic.MAGIC_FIND), 0.01);
        assertEquals(375, player.getAdditionalHearts(), 0.01);
        assertEquals(20, player.getPlayerMeta().getAdditionalHearts(), 0.01, "one row of golden hearts at most");
        assertEquals(1.8, ActiveEffectService.bowDamageMultiplier(player), 0.001);
        assertTrue(player.getItemInMainHand().isAir(), "the potion is used up");

        drink("STRENGTH", 8);
        assertEquals(strength + 98.75, stat(player, ItemStatistic.STRENGTH), 0.01, "the God Potion takes precedence");
    }

    @Test
    void godPotionsAddUpToEightDaysAndStandStillAtHome() {
        for (int i = 0; i < 16; i++) useHeld(ItemType.GOD_POTION);
        assertEquals(192 * HOUR, effects().getGodPotionMs());
        useHeld(ItemType.GOD_POTION);
        assertEquals(192 * HOUR, effects().getGodPotionMs());
        assertFalse(player.getItemInMainHand().isAir(), "one too many is not drunk");

        BuffTestWorld.enter(ServerType.SKYBLOCK_ISLAND);
        ActiveEffectService.second(player);
        assertEquals(192 * HOUR, effects().getGodPotionMs());
        BuffTestWorld.enter(ServerType.SKYBLOCK_HUB);
        ActiveEffectService.second(player);
        assertEquals(192 * HOUR - 1000, effects().getGodPotionMs());
    }

    @Test
    void effectsSurviveASaveAndRunOut() {
        useHeld(ItemType.GOD_POTION);
        drink("COLD_RESISTANCE", 4);
        effects().addMixin(Mixin.SPIDER_EGG, HOUR);
        effects().eat(CenturyCake.EPOCH_CAKE_RED, System.currentTimeMillis());
        effects().toggle(PotionEffectType.BURNING);

        ActiveEffects loaded = ActiveEffects.deserialize(effects().serialize());
        assertEquals(effects().statistics(null).getOverall(), loaded.statistics(null).getOverall());
        assertEquals(2, loaded.cakeStatistics(System.currentTimeMillis()).getOverall(ItemStatistic.STRENGTH));
        assertFalse(loaded.has(PotionEffectType.BURNING));

        loaded.tick(13 * HOUR, true);
        assertEquals(0, loaded.statistics(null).getOverall(ItemStatistic.STRENGTH));
        assertEquals(0, loaded.statistics(null).getOverall(ItemStatistic.CRITICAL_DAMAGE), "mixins need a God Potion");
        assertEquals(List.of(), ActiveEffects.deserialize("{}").listed(), "old profiles load");
    }

    @Test
    void aDisabledEffectStopsWorking() {
        double speed = stat(player, ItemStatistic.SPEED);
        drink("SPEED", 8);
        effects().toggle(PotionEffectType.SPEED);
        assertEquals(speed, stat(player, ItemStatistic.SPEED), 0.01);
        effects().toggle(PotionEffectType.SPEED);
        assertEquals(speed + 40, stat(player, ItemStatistic.SPEED), 0.01);
    }

    @Test
    void theCatacombsPauseEverythingFromOutside() {
        double strength = stat(player, ItemStatistic.STRENGTH);
        useHeld(ItemType.GOD_POTION);
        long remaining = effects().getGodPotionMs();
        BuffTestWorld.enter(ServerType.SKYBLOCK_DUNGEON);
        assertEquals(strength, stat(player, ItemStatistic.STRENGTH), 0.01);
        PotionEffectService.applyToPlayer(player, BuffTestWorld.item(ItemType.DUNGEON_POTION_7).getAttributeHandler().getPotionData());
        assertEquals(strength + 40, stat(player, ItemStatistic.STRENGTH), 0.01);
        assertEquals(1.5, ActiveEffectService.bowDamageMultiplier(player), 0.001);
        ActiveEffectService.second(player);
        BuffTestWorld.enter(ServerType.SKYBLOCK_HUB);
        assertEquals(remaining, effects().getGodPotionMs());
        assertEquals(strength + 98.75, stat(player, ItemStatistic.STRENGTH), 0.01);
    }

    @Test
    void wispsWaterFromTheBossSoftensImmolate() {
        double unprotected = player.reduceTrueDamage(955);
        PotionData water = BuffTestWorld.item(ItemType.WISPS_ICE_FLAVORED_WATER).getAttributeHandler().getPotionData();
        assertTrue(water.isSplash());
        PotionEffectService.applySplashToPlayer(player, water, 0, 0);
        assertEquals(unprotected, player.reduceTrueDamage(955) * 1.25, 0.5);
        assertEquals(300_000, effects().getPotions().get(PotionEffectType.WISPS_ICE_FLAVORED_WATER).remainingMs());
    }

    @Test
    void theCookieGrantsItsBuffAndPaysBitsFromItsPool() {
        double wisdom = stat(player, ItemStatistic.COMBAT_WISDOM);
        double magicFind = stat(player, ItemStatistic.MAGIC_FIND);
        assertEquals(0, BoosterCookies.earn(player, 12), "no bits without a cookie");

        long now = System.currentTimeMillis();
        BoosterCookies.consume(player, now);
        BoosterCookies.consume(player, now);
        assertEquals(now + 8 * 24 * HOUR, player.getBoosterCookieExpirationDate());
        assertEquals(9_600, BoosterCookies.getAvailable(player));
        assertEquals(wisdom + 25, stat(player, ItemStatistic.COMBAT_WISDOM), 0.01);
        assertEquals(magicFind + 10, stat(player, ItemStatistic.MAGIC_FIND), 0.01);

        BoosterCookies.second(player, now + 1000);
        assertEquals(0, player.getBits());
        BoosterCookies.second(player, now + HOUR / 2);
        assertEquals(250, player.getBits());
        assertEquals(9_350, BoosterCookies.getAvailable(player));
    }

    @Test
    void mixinsNeedCookieAndGodPotion() {
        double critDamage = stat(player, ItemStatistic.CRITICAL_DAMAGE);
        useHeld(ItemType.SPIDER_EGG_MIXIN);
        assertTrue(effects().getMixins().isEmpty());
        BoosterCookies.consume(player, System.currentTimeMillis());
        useHeld(ItemType.SPIDER_EGG_MIXIN);
        assertTrue(effects().getMixins().isEmpty());
        useHeld(ItemType.GOD_POTION);
        useHeld(ItemType.SPIDER_EGG_MIXIN);
        assertEquals(36 * HOUR, effects().getMixins().get(Mixin.SPIDER_EGG));
        assertEquals(critDamage + 95, stat(player, ItemStatistic.CRITICAL_DAMAGE), 0.01);
    }

    @Test
    void theNewMixinsGrantTheirStatistics() {
        effects().addGodPotion(HOUR);
        double health = stat(player, ItemStatistic.HEALTH);
        double defense = stat(player, ItemStatistic.DEFENSE);
        double fishingSpeed = stat(player, ItemStatistic.FISHING_SPEED);
        for (Mixin mixin : Mixin.values()) effects().addMixin(mixin, HOUR);
        assertEquals(health + 210, stat(player, ItemStatistic.HEALTH), 0.01);
        assertEquals(defense + 40, stat(player, ItemStatistic.DEFENSE), 0.01);
        assertEquals(fishingSpeed + 30, stat(player, ItemStatistic.FISHING_SPEED), 0.01);
        assertEquals(1.1, AccessoryEffects.weatherMultiplier(player), 1e-9);
        assertTrue(ActiveEffectService.hasMixin(player, Mixin.END_PORTAL_FUMES));
        effects().tick(2 * HOUR, true);
        assertFalse(ActiveEffectService.hasMixin(player, Mixin.END_PORTAL_FUMES));
    }

    @Test
    void everyMixinIsAConfiguredItemThatCanBeDrunk() {
        for (Mixin mixin : Mixin.values()) {
            SkyBlockItem item = BuffTestWorld.item(mixin.getItem());
            assertTrue(item.hasComponent(InteractableComponent.class), mixin.name());
            assertFalse(item.hasComponent(NotFinishedYetComponent.class), mixin.name());
        }
    }

    @Test
    void eachYearInTheCakeBagCountsOnce() {
        SkyBlockItem bag = BuffTestWorld.item(ItemType.NEW_YEAR_CAKE_BAG);
        GUINewYearCakeBag.putCakes(bag, List.of(3, 4, 4, 9));
        SkyBlockItem stored = new SkyBlockItem(bag.getItemStack());
        assertEquals(List.of(3, 4, 4, 9), stored.getAttributeHandler().getCakeBag());
        assertEquals(3, stored.getAttributeHandler().getStatistics().getOverall(ItemStatistic.HEALTH));
    }

    @Test
    void healingAndManaTickAndWoundedHalvesHealing() {
        player.setHealth(10);
        player.setMana(0);
        drink("HEALING", 8);
        drink("MANA", 8);
        ActiveEffectService.second(player);
        assertEquals(50, player.getHealth(), 0.01);
        assertEquals(8, player.getMana(), 0.01);
        drink("WOUNDED", 2);
        player.heal(20);
        assertEquals(60, player.getHealth(), 0.01);
    }

    @Test
    void brewingFollowsTheRealRecipes() {
        SkyBlockItem awkward = BrewingRecipes.brew(BuffTestWorld.item(ItemType.WATER_BOTTLE), BuffTestWorld.item(ItemType.NETHER_WART));
        assertEquals("AWKWARD", awkward.getAttributeHandler().getPotionData().getEffectType());

        SkyBlockItem strength = BrewingRecipes.brew(awkward, BuffTestWorld.item(ItemType.ENCHANTED_BLAZE_ROD));
        assertEquals(5, strength.getAttributeHandler().getPotionData().getLevel());
        strength = BrewingRecipes.brew(strength, BuffTestWorld.item(ItemType.ENCHANTED_GLOWSTONE));
        assertEquals(8, strength.getAttributeHandler().getPotionData().getLevel());
        assertNull(BrewingRecipes.brew(strength, BuffTestWorld.item(ItemType.GLOWSTONE_DUST)), "one glowstone upgrade only");
        strength = BrewingRecipes.brew(strength, BuffTestWorld.item(ItemType.ENCHANTED_REDSTONE_BLOCK));
        assertEquals(2400, strength.getAttributeHandler().getPotionData().getBaseDurationSeconds());

        SkyBlockItem cola = BrewingRecipes.brew(BuffTestWorld.item(ItemType.KNOCKOFF_COLA), BuffTestWorld.item(ItemType.ENCHANTED_BLAZE_ROD));
        PotionData reloaded = new SkyBlockItem(cola.getItemStack()).getAttributeHandler().getPotionData();
        double before = stat(player, ItemStatistic.STRENGTH);
        PotionEffectService.applyToPlayer(player, reloaded);
        assertEquals(before + 42, stat(player, ItemStatistic.STRENGTH), 0.01);
        assertNull(BrewingRecipes.brew(BuffTestWorld.item(ItemType.KNOCKOFF_COLA), BuffTestWorld.item(ItemType.SUGAR)));

        SkyBlockItem god = BrewingRecipes.brew(BuffTestWorld.item(ItemType.GOD_POTION), BuffTestWorld.item(ItemType.ZOMBIE_BRAIN_MIXIN));
        assertEquals(List.of(Mixin.ZOMBIE_BRAIN), Consumables.mixins(new SkyBlockItem(god.getItemStack())));
        assertNull(BrewingRecipes.brew(god, BuffTestWorld.item(ItemType.ZOMBIE_BRAIN_MIXIN)));
    }

    private ActiveEffects effects() {
        return ActiveEffectService.stored(player);
    }

    private void drink(String effect, int level) {
        PotionEffectService.applyToPlayer(player, new PotionData(effect, level, 180));
    }

    private void useHeld(ItemType type) {
        SkyBlockItem item = BuffTestWorld.item(type);
        player.setItemInMainHand(ItemStack.AIR);
        player.setItemInMainHand(item.getItemStack());
        if (type == ItemType.GOD_POTION) Consumables.drinkGodPotion(player, item);
        else Consumables.drinkMixin(player, item);
    }
}
