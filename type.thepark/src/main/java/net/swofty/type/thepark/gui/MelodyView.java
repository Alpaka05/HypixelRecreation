package net.swofty.type.thepark.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.harp.HarpSong;
import net.swofty.type.skyblockgeneric.harp.HarpSongs;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MelodyView implements View<MelodyView.State> {
    private static final int[] SONG_SLOTS = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22};

    /** @param selected the song that was played last */
    public record State(@Nullable HarpSong selected) {
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return new ViewConfiguration<>("Melody", InventoryType.CHEST_5_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 40);
        for (int index = 0; index < HarpSongs.PLAYABLE.size(); index++) {
            HarpSong song = HarpSongs.PLAYABLE.get(index);
            layout.slot(SONG_SLOTS[index], (s, c) -> songItem((SkyBlockPlayer) c.player(), song, s.selected() == song),
                    (_, c) -> play(c, song));
        }
    }

    private static void play(ViewContext ctx, HarpSong song) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        if (!HarpSongs.isUnlocked(player, song)) return;
        SkyBlockPlayer occupant = HarpView.occupy(player);
        if (occupant != player) {
            player.sendMessage("<d>[Harp] <c>{} <c>is already using the Harp!", occupant.getFullDisplayName());
            return;
        }
        ctx.replace(new HarpView(song));
    }

    private static ItemStack.Builder songItem(SkyBlockPlayer player, HarpSong song, boolean selected) {
        HarpSong.Difficulty difficulty = song.getDifficulty();
        boolean unlocked = HarpSongs.isUnlocked(player, song);
        int best = HarpSongs.getBest(player, song);

        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<8>{} Song", difficulty.getDisplayName()));
        lore.add(Text.empty());
        lore.add(best < 0 ? Text.of("<7>Best: <c>N/A") : Text.of("<7>Best: <a>{}%!", best));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Rewards:"));
        lore.add(Text.of("<8>+<b>{}✎ Intelligence", difficulty.getIntelligence()));
        lore.add(Text.of("<8>+<b>{} SkyBlock XP", difficulty.getXpPerScore() * HarpSongs.XP_SCORES.length));
        lore.add(Text.empty());
        if (!unlocked) lore.add(Text.of("<c>Score {}% on previous!", HarpSongs.MASTERED));
        else lore.add(Text.of(selected ? "<a>Song is selected!" : "<e>Click to play!"));
        return ItemStacks.item(unlocked ? Material.NOTE_BLOCK : Material.GRAY_DYE,
                Text.of(unlocked ? "<a>{}" : "<c>{}", song.getDisplayName()), lore);
    }
}
