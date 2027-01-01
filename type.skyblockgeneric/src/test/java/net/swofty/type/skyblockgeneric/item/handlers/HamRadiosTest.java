package net.swofty.type.skyblockgeneric.item.handlers;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.potion.BuffTestWorld;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HamRadiosTest {
    private final List<SkyBlockPlayer> players = new ArrayList<>();
    private HypixelTypeLoader originalTypeLoader;
    private Instance world;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void load() throws Exception {
        BuffTestWorld.initialize();
        Map<String, Object> items = YamlFileUtils.loadYaml(new File("../configuration/skyblock/items/combat/blaze_slayer.yml"));
        ((List<Map<String, Object>>) items.get("items")).forEach(ItemConfigParser::parseItem);
    }

    @BeforeEach
    void enter() {
        originalTypeLoader = BuffTestWorld.enter(ServerType.SKYBLOCK_CRIMSON_ISLE);
        world = BuffTestWorld.instance();
    }

    @AfterEach
    void leave() {
        HamRadios.update(List.of());
        players.forEach(player -> PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid()));
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void exactlyTwoPlayersShareTheFullBonus() {
        SkyBlockPlayer first = listener(0);
        double trueDefense = BuffTestWorld.stat(first, ItemStatistic.TRUE_DEFENSE);
        HamRadios.update(players);
        assertBonus(first, 30, 20, 2.5, 1);
        assertEquals(trueDefense + 20, BuffTestWorld.stat(first, ItemStatistic.TRUE_DEFENSE), 1e-6);

        SkyBlockPlayer second = listener(HamRadios.RANGE);
        HamRadios.update(players);
        assertBonus(first, 60, 40, 5, 2);
        assertBonus(second, 60, 40, 5, 2);

        listener(50);
        HamRadios.update(players);
        assertBonus(first, 0, 0, 0, 0);
    }

    @Test
    void distanceAndChannelSeparateListeners() {
        SkyBlockPlayer first = listener(0);
        listener(HamRadios.RANGE + 1);
        HamRadios.update(players);
        assertBonus(first, 30, 20, 2.5, 1);

        players.removeLast();
        SkyBlockPlayer near = listener(5);
        HamRadios.switchChannel(near, new SkyBlockItem(near.getItemInMainHand()));
        HamRadios.update(players);
        assertBonus(first, 30, 20, 2.5, 1);
        for (int i = 0; i < 8; i++) HamRadios.switchChannel(near, new SkyBlockItem(near.getItemInMainHand()));
        HamRadios.update(players);
        assertBonus(first, 60, 40, 5, 2);
    }

    @Test
    void theChannelIsSavedOnTheRadio() {
        SkyBlockPlayer player = listener(0);
        for (int i = 0; i < 8; i++) HamRadios.switchChannel(player, new SkyBlockItem(player.getItemInMainHand()));
        assertTrue(HamRadios.lore(new SkyBlockItem(player.getItemInMainHand()), player)
                .contains("<7>Your channel: <b>103.5 FM"));
    }

    private SkyBlockPlayer listener(double x) {
        SkyBlockPlayer player = BuffTestWorld.player(world, new Pos(x, 40, 0));
        player.setItemInMainHand(new SkyBlockItem(ItemType.BLAZETEKK_HAM_RADIO).getItemStack());
        players.add(player);
        return player;
    }

    private static void assertBonus(SkyBlockPlayer player, double defense, double trueDefense, double wisdom, double vitality) {
        assertEquals(defense, HamRadios.statistics(player).getOverall(ItemStatistic.DEFENSE), 1e-6);
        assertEquals(trueDefense, HamRadios.statistics(player).getOverall(ItemStatistic.TRUE_DEFENSE), 1e-6);
        assertEquals(wisdom, HamRadios.statistics(player).getOverall(ItemStatistic.COMBAT_WISDOM), 1e-6);
        assertEquals(vitality, HamRadios.statistics(player).getOverall(ItemStatistic.VITALITY), 1e-6);
    }
}
