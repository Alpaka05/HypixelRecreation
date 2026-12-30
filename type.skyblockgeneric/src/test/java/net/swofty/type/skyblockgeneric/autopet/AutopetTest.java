package net.swofty.type.skyblockgeneric.autopet;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.skyblockgeneric.autopet.AutopetRule.Except;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAutopet;
import net.swofty.type.skyblockgeneric.item.pet.PetTestPlayer;
import net.swofty.type.skyblockgeneric.potion.BuffTestWorld;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AutopetTest {
    private HypixelTypeLoader originalTypeLoader;
    private PetTestPlayer player;
    private DatapointAutopet.AutopetData data;

    @BeforeAll
    static void load() throws Exception {
        PetTestPlayer.loadItems();
    }

    @BeforeEach
    void join() {
        originalTypeLoader = BuffTestWorld.enter(ServerType.SKYBLOCK_HUB);
        player = new PetTestPlayer();
        player.own(ItemType.LION_PET, Rarity.LEGENDARY, 100);
        player.own(ItemType.BEE_PET, Rarity.RARE, 10);
        data = Autopet.data(player);
    }

    @AfterEach
    void leave() {
        player.leave();
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    private void rule(ItemType pet, AutopetTrigger trigger, String option, Except... exceptions) {
        data.getRules().add(new AutopetRule(pet, trigger, option, List.of(exceptions)));
    }

    private ItemType fire(AutopetTrigger trigger, String... options) {
        data.setLastActivation(0);
        Autopet.fire(player, trigger, options);
        var pet = player.getPetData().getEnabledPet();
        return pet == null ? null : pet.getAttributeHandler().getPotentialType();
    }

    @Test
    void packsUnlockTwoRulesUpToTwentyEight() {
        assertEquals(0, data.getUnlockedRules());
        for (int pack = 1; pack <= 14; pack++) {
            assertTrue(Autopet.consumePack(player));
            assertEquals(pack * 2, data.getUnlockedRules());
        }
        assertFalse(Autopet.consumePack(player));
        assertEquals(28, data.getUnlockedRules());
    }

    @Test
    void equipsThePetOnceAndSaysSoLikeHypixel() {
        rule(ItemType.LION_PET, AutopetTrigger.GAIN_SKILL_XP, "COMBAT");
        assertNull(fire(AutopetTrigger.GAIN_SKILL_XP, "MINING"));
        assertNull(fire(AutopetTrigger.THROW_HOOK));
        assertEquals(ItemType.LION_PET, fire(AutopetTrigger.GAIN_SKILL_XP, "COMBAT"));
        assertEquals(ItemType.LION_PET, fire(AutopetTrigger.GAIN_SKILL_XP, "COMBAT"));
        assertEquals(List.of("Autopet equipped your [Lvl 100] Lion! VIEW RULE"), player.plainMessages());

        Component message = player.messages.getFirst();
        assertNotNull(message.clickEvent());
        String hover = PlainTextComponentSerializer.plainText().serialize((Component) message.hoverEvent().value());
        assertTrue(hover.startsWith("When:\nYou gain Combat XP\n\nEquip: [Lvl 100] Lion"), hover);
    }

    @Test
    void swapsWaitTwoTicksAndAMissingPetIsSkipped() {
        rule(ItemType.TIGER_PET, AutopetTrigger.THROW_HOOK, null);
        rule(ItemType.LION_PET, AutopetTrigger.THROW_HOOK, null);
        rule(ItemType.BEE_PET, AutopetTrigger.ENTER_COMBAT, null);
        assertEquals(ItemType.LION_PET, fire(AutopetTrigger.THROW_HOOK));
        data.setLastActivation(System.currentTimeMillis() + 10_000);
        Autopet.fire(player, AutopetTrigger.ENTER_COMBAT);
        assertEquals(ItemType.LION_PET, player.getPetData().getEnabledPet().getAttributeHandler().getPotentialType());
        assertEquals(ItemType.BEE_PET, fire(AutopetTrigger.ENTER_COMBAT));
    }

    @Test
    void noMoreThanTwoRulesActivateTogether() {
        rule(ItemType.LION_PET, AutopetTrigger.THROW_HOOK, null);
        rule(ItemType.BEE_PET, AutopetTrigger.THROW_HOOK, null);
        rule(ItemType.LION_PET, AutopetTrigger.THROW_HOOK, null);
        assertEquals(ItemType.BEE_PET, fire(AutopetTrigger.THROW_HOOK));
        assertEquals(2, player.messages.size());
    }

    @Test
    void exceptionsKeepTheCurrentPet() {
        rule(ItemType.LION_PET, AutopetTrigger.THROW_HOOK, null, new Except(AutopetException.IN_ISLAND, "SKYBLOCK_HUB"));
        rule(ItemType.LION_PET, AutopetTrigger.OPEN_GIFT, null, new Except(AutopetException.NOT_IN_ISLAND, "SKYBLOCK_HUB"));
        rule(ItemType.BEE_PET, AutopetTrigger.ENTER_COMBAT, null, new Except(AutopetException.PET_EQUIPPED, "LION_PET"));
        rule(ItemType.BEE_PET, AutopetTrigger.START_SLAYER, null, new Except(AutopetException.SLAYER_QUEST, null),
                new Except(AutopetException.SLAYER_BOSS, null));
        assertNull(fire(AutopetTrigger.THROW_HOOK));
        assertEquals(ItemType.LION_PET, fire(AutopetTrigger.OPEN_GIFT));
        assertEquals(ItemType.LION_PET, fire(AutopetTrigger.ENTER_COMBAT));
        assertEquals(ItemType.BEE_PET, fire(AutopetTrigger.START_SLAYER));
    }

    @Test
    void enteringCombatFiresOnlyWhenItBegins() {
        rule(ItemType.LION_PET, AutopetTrigger.ENTER_COMBAT, null);
        player.enterCombat();
        assertNotNull(player.getPetData().getEnabledPet());
        player.getPetData().deselectCurrent();
        data.setLastActivation(0);
        player.enterCombat();
        assertNull(player.getPetData().getEnabledPet());
    }

    @Test
    void rulesHoldFiveExceptionsAndSurviveSaving() {
        AutopetRule rule = new AutopetRule(ItemType.LION_PET, AutopetTrigger.BOSS_SPAWN, AutopetOptions.ANY_BOSS, List.of());
        for (int i = 0; i < 6; i++) rule = rule.withException(new Except(AutopetException.THURSDAY, null));
        assertEquals(5, rule.exceptions().size());
        rule = rule.withoutException(0).withException(new Except(AutopetException.IN_ISLAND, "SKYBLOCK_HUB"));
        data.getRules().add(rule);
        rule(ItemType.BEE_PET, AutopetTrigger.LOGIN, null);
        data.setUnlockedRules(4);

        DatapointAutopet saved = new DatapointAutopet("autopet");
        saved.value = data;
        DatapointAutopet loaded = (DatapointAutopet) saved.deepClone();
        assertEquals(data.getRules(), loaded.getValue().getRules());
        assertEquals(4, loaded.getValue().getUnlockedRules());
    }

    /** Every kill and Skill XP gain asks for the rules, so 100,000 of them have to pass without being noticed. */
    @Test
    void rulesThatDoNotMatchCostNextToNothing() {
        for (int i = 0; i < Autopet.MAX_RULES; i++) rule(ItemType.LION_PET, AutopetTrigger.KILL_MOB, "OTHER_" + i);
        long start = System.nanoTime();
        for (int i = 0; i < 100_000; i++) Autopet.fire(player, AutopetTrigger.KILL_MOB, "FAMILY", "", "");
        assertTrue(System.nanoTime() - start < 5_000_000_000L);
        assertNull(player.getPetData().getEnabledPet());
    }
}
