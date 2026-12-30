package net.swofty.type.skyblockgeneric.harp;

import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HarpSongsTest {
    private SkyBlockPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void load() throws IOException {
        LevelTestServer.load();
        ((List<Map<String, Object>>) YamlFileUtils.loadYaml(new File("./configuration/skyblock/items/accessories/accessories.yml")).get("items"))
                .stream().filter(item -> "MELODY_HAIR".equals(item.get("id"))).forEach(ItemConfigParser::parseItem);
    }

    @BeforeEach
    void createPlayer() {
        player = LevelTestServer.player();
        player.getSkyBlockExperience().setAttachedPlayer(player);
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    private double harpXp() {
        return SkyBlockLevelTask.HARP_SONGS.getXp(player.getSkyBlockExperience());
    }

    private double intelligence() {
        return HarpSongs.getStatistics(player).getOverall(ItemStatistic.INTELLIGENCE);
    }

    @Test
    void aSongUnlocksTheNextAndPaysOnce() {
        assertTrue(HarpSongs.isUnlocked(player, HarpSong.HYMN_TO_THE_JOY));
        assertFalse(HarpSongs.isUnlocked(player, HarpSong.FRERE_JACQUES));
        assertEquals(-1, HarpSongs.getBest(player, HarpSong.HYMN_TO_THE_JOY));

        HarpSongs.complete(player, HarpSong.HYMN_TO_THE_JOY, 75);
        assertEquals(2, harpXp());
        assertEquals(0, intelligence());
        assertFalse(HarpSongs.isUnlocked(player, HarpSong.FRERE_JACQUES));

        HarpSongs.complete(player, HarpSong.HYMN_TO_THE_JOY, 90);
        HarpSongs.complete(player, HarpSong.HYMN_TO_THE_JOY, 100);
        HarpSongs.complete(player, HarpSong.HYMN_TO_THE_JOY, 20);
        assertEquals(100, HarpSongs.getBest(player, HarpSong.HYMN_TO_THE_JOY));
        assertEquals(4, harpXp());
        assertEquals(1, intelligence());
        assertTrue(HarpSongs.isUnlocked(player, HarpSong.FRERE_JACQUES));
    }

    @Test
    void masteringElevenSongsGivesTheHairOnce() {
        for (HarpSong song : HarpSongs.PLAYABLE) {
            assertEquals(0, player.countItem(ItemType.MELODY_HAIR));
            HarpSongs.complete(player, song, 90);
        }
        assertEquals(1, player.countItem(ItemType.MELODY_HAIR));
        assertEquals(26, intelligence());
        assertEquals(140, harpXp());

        HarpSongs.complete(player, HarpSong.LA_VIE_EN_ROSE, 100);
        assertEquals(1, player.countItem(ItemType.MELODY_HAIR));
        assertEquals(140, harpXp());
    }
}
